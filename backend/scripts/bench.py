#!/usr/bin/env python3
"""
Parse go test -bench output and save results to JSON, then compare with previous results.

Usage:
    # Step 1: Parse benchmark output -> JSON
    go test -run=^$ -bench=. -benchmem ./internal/service/ 2>&1 | python3 scripts/parse_bench.py --input - --output benchmark_results.json

    # Step 2: Compare with previous results (in CI)
    python3 scripts/compare_bench.py --current benchmark_results.json --previous benchmark_previous.json --threshold 0.2

The comparison script:
    - Loads current and previous benchmark JSON files
    - Compares ops/sec for each benchmark (higher is better)
    - If regression > threshold (default 20%), exits with error and prints alert
    - Always outputs comparison summary
"""

import argparse
import json
import os
import re
import sys
from datetime import datetime


def parse_go_bench_output(output: str) -> list[dict]:
    """
    Parse go test -bench text output into a list of benchmark results.

    Example output line:
    BenchmarkConsumeInventory-12   	     57000	     21506 ns/op	       2552 B/op	       83 allocs/op
    BenchmarkForecast-12           	       100	  11101041 ns/op	    2989715 B/op	    67054 allocs/op

    With -count=N, each benchmark runs N times producing N lines.
    We keep only the last (most stable median) result per benchmark name.
    """
    # First pass: collect all results per benchmark
    bench_data: dict[str, list[dict]] = {}

    for line in output.splitlines():
        line = line.strip()
        if not line.startswith("Benchmark"):
            continue

        # Parse: BenchmarkName-12    \t   N\t   ns/op\t   B/op\t   allocs/op
        m = re.match(
            r"^(Benchmark\w+)-\d+\s+(\d+)\s+(\d+)\s+ns/op\s+([\d.]+)\s+B/op\s+(\d+)\s+allocs/op",
            line,
        )
        if not m:
            # Try without -12 suffix
            m = re.match(
                r"^(Benchmark\w+)\s+(\d+)\s+(\d+)\s+ns/op\s+([\d.]+)\s+B/op\s+(\d+)\s+allocs/op",
                line,
            )
        if not m:
            continue

        name = m.group(1)
        ops_per_sec = int(m.group(2))
        ns_per_op = int(m.group(3))
        bytes_per_op = int(float(m.group(4)))
        allocs_per_op = int(m.group(5))

        entry = {
            "name": name,
            "ops_per_sec": ops_per_sec,
            "ns_per_op": ns_per_op,
            "bytes_per_op": bytes_per_op,
            "allocs_per_op": allocs_per_op,
        }
        bench_data.setdefault(name, []).append(entry)

    # Keep only the last result for each benchmark (most stable with -count=N)
    results = [entries[-1] for entries in bench_data.values()]
    return results


def load_previous(path: str) -> dict:
    if not os.path.exists(path):
        return {}
    with open(path) as f:
        return json.load(f)


def compare_results(current: list[dict], previous: list[dict], threshold: float) -> tuple[list[dict], bool]:
    """
    Compare current vs previous benchmark results.

    Returns (alerts, has_regression) where:
    - alerts: list of comparison entries
    - has_regression: True if any benchmark regressed beyond threshold
    """
    prev_map = {r["name"]: r for r in previous}
    alerts = []
    has_regression = False

    for cur in current:
        name = cur["name"]
        entry = {"name": name, "current": cur}

        if name in prev_map:
            prev = prev_map[name]
            entry["previous"] = prev

            # Ops/sec: higher is better; regression = (prev - cur) / prev
            if prev["ops_per_sec"] > 0:
                pct_change = (cur["ops_per_sec"] - prev["ops_per_sec"]) / prev["ops_per_sec"]
            else:
                pct_change = 0.0
            entry["pct_change_ops"] = round(pct_change * 100, 2)

            # Regression: current ops/sec is lower by more than threshold
            if pct_change < -threshold:
                entry["regression"] = True
                entry["severity"] = "error" if pct_change < -0.5 else "warning"
                has_regression = True
            else:
                entry["regression"] = False
        else:
            entry["previous"] = None
            entry["pct_change_ops"] = None
            entry["regression"] = False
            entry["note"] = "no previous data"

        alerts.append(entry)

    return alerts, has_regression


def print_comparison(alerts: list[dict]):
    print("\n" + "=" * 70)
    print("BENCHMARK COMPARISON REPORT")
    print("=" * 70)

    now = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    print(f"Generated: {now}\n")

    print(f"{'Benchmark':<35} {'Ops/sec':>12} {'Prev Ops/sec':>14} {'Change':>10} {'Status'}")
    print("-" * 70)

    for entry in alerts:
        name = entry["name"]
        cur = entry["current"]
        prev = entry.get("previous")
        pct = entry.get("pct_change_ops")
        regressed = entry.get("regression", False)

        cur_ops = f"{cur['ops_per_sec']:>12,}"
        if prev:
            prev_ops = f"{prev['ops_per_sec']:>14,}"
            pct_str = f"{pct:>+9.1f}%"
        else:
            prev_ops = "          N/A"
            pct_str = "      N/A"

        if regressed:
            status = "⚠ REGRESSION"
        elif pct is not None and pct > 0:
            status = "✓ improved"
        elif pct == 0:
            status = "  unchanged"
        else:
            status = "  baseline"

        print(f"{name:<35} {cur_ops} {prev_ops} {pct_str}  {status}")

    print("-" * 70)

    # Summary
    regressions = [e for e in alerts if e.get("regression")]
    if regressions:
        print(f"\n⚠ {len(regressions)} BENCHMARK REGRESSION(S) DETECTED:")
        for e in regressions:
            pct = e.get("pct_change_ops", 0)
            print(f"  - {e['name']}: {pct:+.1f}% (threshold: regression if < 0)")
    else:
        print("\n✓ No performance regressions detected.")


def cmd_parse(args):
    """Parse benchmark text output to JSON."""
    if args.input == "-":
        output = sys.stdin.read()
    else:
        with open(args.input) as f:
            output = f.read()

    results = parse_go_bench_output(output)

    if not results:
        print("ERROR: No benchmark results found in input", file=sys.stderr)
        sys.exit(1)

    print(f"Parsed {len(results)} benchmark results:", file=sys.stderr)
    for r in results:
        print(f"  {r['name']}: {r['ops_per_sec']:,} ops/sec", file=sys.stderr)

    meta = {
        "_meta": {
            "timestamp": datetime.now().isoformat(),
            "goos": os.environ.get("GOOS", "unknown"),
            "goarch": os.environ.get("GOARCH", "unknown"),
        },
        "results": results,
    }

    with open(args.output, "w") as f:
        json.dump(meta, f, indent=2)

    print(f"Written to {args.output}", file=sys.stderr)


def cmd_compare(args):
    """Compare current vs previous benchmark results."""
    current_data = load_previous(args.current)
    previous_data = load_previous(args.previous)

    current = current_data.get("results", [])
    previous = previous_data.get("results", [])

    if not current:
        print(f"ERROR: No results in {args.current}", file=sys.stderr)
        sys.exit(1)

    alerts, has_regression = compare_results(current, previous, args.threshold)
    print_comparison(alerts)

    # Write comparison JSON
    comparison = {
        "_meta": {
            "timestamp": datetime.now().isoformat(),
            "threshold": args.threshold,
            "current_file": args.current,
            "previous_file": args.previous,
        },
        "alerts": alerts,
        "has_regression": has_regression,
    }
    with open(args.output, "w") as f:
        json.dump(comparison, f, indent=2)

    print(f"\nComparison JSON written to {args.output}", file=sys.stderr)

    if has_regression:
        print("\n⚠ EXITING WITH ERROR: Performance regression detected.", file=sys.stderr)
        sys.exit(1)
    else:
        print("\n✓ All benchmarks within tolerance.", file=sys.stderr)
        sys.exit(0)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Parse and compare Go benchmark results")
    sub = parser.add_subparsers(required=True)

    p_parse = sub.add_parser("parse", help="Parse go test -bench output to JSON")
    p_parse.add_argument("--input", default="-", help="Input file (default: stdin)")
    p_parse.add_argument("--output", default="benchmark_results.json", help="Output JSON file")

    p_compare = sub.add_parser("compare", help="Compare current vs previous benchmark JSON")
    p_compare.add_argument("--current", required=True, help="Current benchmark JSON")
    p_compare.add_argument("--previous", required=True, help="Previous benchmark JSON")
    p_compare.add_argument("--threshold", type=float, default=0.20, help="Regression threshold (0.20 = 20%%)")
    p_compare.add_argument("--output", default="benchmark_comparison.json", help="Output comparison JSON")

    args = parser.parse_args()

    if args == argparse.Namespace():
        parser.print_help()
        sys.exit(1)

    if sys.argv[1] == "parse":
        cmd_parse(args)
    elif sys.argv[1] == "compare":
        cmd_compare(args)
