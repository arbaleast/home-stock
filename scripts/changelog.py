#!/usr/bin/env python3
"""
Changelog generator for HomeStock.

Parses git history following Conventional Commits and generates
changelog entries for the specified version or date range.

Usage:
    python3 changelog.py --version 1.2.0
    python3 changelog.py --since v1.1.0 --until v1.2.0
    python3 changelog.py --last-week
"""

import subprocess
import re
import argparse
from datetime import datetime, timedelta
from collections import defaultdict

# Conventional commit type mapping
TYPE_MAP = {
    'feat': 'Added',
    'fix': 'Fixed',
    'docs': 'Documentation',
    'style': 'Style',
    'refactor': 'Refactored',
    'perf': 'Performance',
    'test': 'Tests',
    'build': 'Build',
    'ci': 'CI',
    'chore': 'Chore',
}

def run_git_log(since=None, until=None):
    """Return list of commit dicts."""
    cmd = ['git', 'log', '--oneline', '--no-decorate']
    if since:
        cmd.append(f'{since}..{until or "HEAD"}')
    elif until:
        cmd.append(f'..{until}')
    out = subprocess.check_output(cmd, text=True).strip()
    commits = []
    for line in out.split('\n'):
        if not line:
            continue
        hash_msg = line.split(' ', 1)
        if len(hash_msg) != 2:
            continue
        commits.append({
            'hash': hash_msg[0],
            'message': hash_msg[1]
        })
    return commits

def parse_commit_message(msg):
    """Parse conventional commit message."""
    # pattern: type(scope): description
    pattern = r'^(\w+)(?:\(([^)]+)\))?(!?):\s*(.+)$'
    match = re.match(pattern, msg)
    if not match:
        return None
    typ, scope, breaking, desc = match.groups()
    return {
        'type': typ,
        'scope': scope,
        'breaking': breaking == '!',
        'description': desc.strip()
    }

def generate_changelog(commits):
    """Group commits by type and format."""
    groups = defaultdict(list)
    for commit in commits:
        parsed = parse_commit_message(commit['message'])
        if not parsed:
            continue
        typ = parsed['type']
        desc = parsed['description']
        if parsed['scope']:
            desc = f"**{parsed['scope']}**: {desc}"
        groups[typ].append(desc)
    
    # Output sections
    lines = []
    for section in ['feat', 'fix', 'docs', 'refactor', 'perf', 'test', 'build', 'ci', 'chore']:
        if section not in groups:
            continue
        lines.append(f"### {TYPE_MAP.get(section, section.capitalize())}")
        for desc in groups[section]:
            lines.append(f"- {desc}")
        lines.append("")
    return '\n'.join(lines)

def main():
    parser = argparse.ArgumentParser(description='Generate changelog from git commits')
    parser.add_argument('--since', help='Start ref (tag, commit, date)')
    parser.add_argument('--until', default='HEAD', help='End ref (default: HEAD)')
    parser.add_argument('--version', help='Version tag (e.g., 1.2.0)')
    parser.add_argument('--last-week', action='store_true', help='Since 7 days ago')
    args = parser.parse_args()

    since = args.since
    if args.last_week:
        since = (datetime.now() - timedelta(days=7)).strftime('%Y-%m-%d')
    if args.version:
        # If version given, get previous tag
        pass

    commits = run_git_log(since, args.until)
    changelog = generate_changelog(commits)
    if changelog:
        print(changelog)
    else:
        print("No conventional commits found in the range.")

if __name__ == '__main__':
    main()