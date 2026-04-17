package logging

import (
	"crypto/rand"
	"encoding/hex"
	"log/slog"
	"time"

	"github.com/gin-gonic/gin"
)

const (
	TraceIDHeader = "X-Trace-ID"
	SlowThreshold = 500 * time.Millisecond
)

// RequestLogger returns a Gin middleware that:
// - Generates/propagates trace_id per request
// - Logs requests in JSON format via slog
// - Logs slow requests (>500ms) with WARN level
func RequestLogger(logger *slog.Logger) gin.HandlerFunc {
	return func(c *gin.Context) {
		// Get or generate trace_id
		traceID := c.GetHeader(TraceIDHeader)
		if traceID == "" {
			b := make([]byte, 16)
			rand.Read(b)
			traceID = hex.EncodeToString(b)
		}
		c.Set("trace_id", traceID)
		c.Header(TraceIDHeader, traceID)

		start := time.Now()
		path := c.Request.URL.Path
		query := c.Request.URL.RawQuery

		c.Next()

		latency := time.Since(start)
		status := c.Writer.Status()

		if latency > SlowThreshold {
			logger.LogAttrs(c.Request.Context(), slog.LevelWarn, "slow request",
				slog.String("trace_id", traceID),
				slog.String("method", c.Request.Method),
				slog.String("path", path),
				slog.Int("status", status),
				slog.Int64("latency_ms", latency.Milliseconds()),
				slog.String("client_ip", c.ClientIP()),
				slog.String("query", query),
			)
		} else {
			logger.LogAttrs(c.Request.Context(), slog.LevelInfo, "request",
				slog.String("trace_id", traceID),
				slog.String("method", c.Request.Method),
				slog.String("path", path),
				slog.Int("status", status),
				slog.Int64("latency_ms", latency.Milliseconds()),
				slog.String("client_ip", c.ClientIP()),
				slog.String("query", query),
			)
		}
	}
}
