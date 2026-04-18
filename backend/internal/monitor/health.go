package monitor

import (
	"database/sql"
	"encoding/json"
	"log/slog"
	"os"
	"runtime"
	"time"
)

type HealthStatus struct {
	Ts           string `json:"ts"`
	Status       string `json:"status"`
	DBOK         bool   `json:"db_ok"`
	ResponseMs   int64  `json:"response_time_ms"`
	Version      string `json:"version"`
	Uptime       string `json:"uptime"`
	GoVersion    string `json:"go_version"`
	NumGoroutine int    `json:"goroutines"`
	MemAllocMB   uint64 `json:"mem_alloc_mb"`
}

const LogPath = "/tmp/homestock-health.log"
const Version = "1.0.0"

var startTime = time.Now()
var stopCh chan struct{}

func Check(db *sql.DB) *HealthStatus {
	checkStart := time.Now()
	s := &HealthStatus{
		Ts:        time.Now().Format("2006-01-02T15:04:05Z07:00"),
		Status:    "ok",
		DBOK:      true,
		Version:   Version,
		Uptime:    time.Since(startTime).Round(time.Second).String(),
		GoVersion: runtime.Version(),
	}

	// DB ping
	if err := db.Ping(); err != nil {
		s.Status = "db_error"
		s.DBOK = false
	}

	var m runtime.MemStats
	runtime.ReadMemStats(&m)
	s.NumGoroutine = runtime.NumGoroutine()
	s.MemAllocMB = m.Alloc / 1024 / 1024
	s.ResponseMs = time.Since(checkStart).Milliseconds()
	return s
}

func LogCheck(db *sql.DB) {
	s := Check(db)
	data, err := json.Marshal(s)
	if err != nil {
		slog.Error("health: marshal error", "error", err)
		return
	}
	f, err := os.OpenFile(LogPath, os.O_APPEND|os.O_CREATE|os.O_WRONLY, 0644)
	if err != nil {
		slog.Error("health: open log error", "error", err)
		return
	}
	defer f.Close()
	f.Write(append(data, '\n'))
}

// StartPeriodic starts a goroutine that logs health every interval
func StartPeriodic(db *sql.DB, interval time.Duration) {
	stopCh = make(chan struct{})
	go func() {
		ticker := time.NewTicker(interval)
		defer ticker.Stop()
		LogCheck(db)
		for {
			select {
			case <-stopCh:
				return
			case <-ticker.C:
				LogCheck(db)
			}
		}
	}()
}

func Stop() {
	if stopCh != nil {
		close(stopCh)
	}
}
