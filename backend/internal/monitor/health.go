package monitor

import (
	"database/sql"
	"encoding/json"
	"log"
	"os"
	"time"
)

type HealthStatus struct {
	Ts           string  `json:"ts"`
	Status      string  `json:"status"`
	DBOK        bool    `json:"db_ok"`
	ResponseMs  int64   `json:"response_time_ms"`
	Version     string  `json:"version"`
}

const LogPath = "/tmp/homestock-health.log"
const Version = "1.0.0"

func Check(db *sql.DB) *HealthStatus {
	start := time.Now()
	status := &HealthStatus{
		Ts:      time.Now().Format("2006-01-02T15:04:05Z07:00"),
		Status:  "ok",
		DBOK:    true,
		Version: Version,
	}

	// DB ping
	if err := db.Ping(); err != nil {
		status.Status = "db_error"
		status.DBOK = false
	}

	status.ResponseMs = time.Since(start).Milliseconds()
	return status
}

func LogCheck(db *sql.DB) {
	s := Check(db)
	data, err := json.Marshal(s)
	if err != nil {
		log.Printf("health: marshal error: %v", err)
		return
	}
	f, err := os.OpenFile(LogPath, os.O_APPEND|os.O_CREATE|os.O_WRONLY, 0644)
	if err != nil {
		log.Printf("health: open log error: %v", err)
		return
	}
	defer f.Close()
	f.Write(append(data, '\n'))
}

// StartPeriodic starts a goroutine that logs health every interval
func StartPeriodic(db *sql.DB, interval time.Duration) {
	go func() {
		ticker := time.NewTicker(interval)
		defer ticker.Stop()
		// Run immediately
		LogCheck(db)
		for {
			<-ticker.C
			LogCheck(db)
		}
	}()
}
