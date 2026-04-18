package auth

import (
	"errors"
	"net/http"
	"time"

	"github.com/gin-gonic/gin"
	"github.com/golang-jwt/jwt/v5"
)

const (
	TokenExpiry    = 24 * time.Hour
	RefreshExpiry  = 7 * 24 * time.Hour
	TokenCtxKey    = "user_id"
	UsernameCtxKey = "username"
)

var (
	jwtSecret []byte
)

func Init(secret string) {
	jwtSecret = []byte(secret)
}

type Claims struct {
	UserID   int64  `json:"user_id"`
	Username string `json:"username"`
	Type     string `json:"type,omitempty"`
	jwt.RegisteredClaims
}

func GenerateToken(userID int64, username string) (string, int64, error) {
	now := time.Now()
	expires := now.Add(TokenExpiry)

	claims := &Claims{
		UserID:   userID,
		Username: username,
		RegisteredClaims: jwt.RegisteredClaims{
			ExpiresAt: jwt.NewNumericDate(expires),
			IssuedAt:  jwt.NewNumericDate(now),
		},
	}

	token := jwt.NewWithClaims(jwt.SigningMethodHS256, claims)
	tokenString, err := token.SignedString(jwtSecret)
	if err != nil {
		return "", 0, err
	}

	return tokenString, expires.Unix(), nil
}

func GenerateRefreshToken(userID int64, username string) (string, int64, error) {
	now := time.Now()
	expires := now.Add(RefreshExpiry)

	claims := &Claims{
		UserID:   userID,
		Username: username,
		Type:     "refresh",
		RegisteredClaims: jwt.RegisteredClaims{
			ExpiresAt: jwt.NewNumericDate(expires),
			IssuedAt:  jwt.NewNumericDate(now),
		},
	}

	token := jwt.NewWithClaims(jwt.SigningMethodHS256, claims)
	tokenString, err := token.SignedString(jwtSecret)
	if err != nil {
		return "", 0, err
	}

	return tokenString, expires.Unix(), nil
}

func ValidateToken(tokenString string) (*Claims, error) {
	token, err := jwt.ParseWithClaims(tokenString, &Claims{}, func(token *jwt.Token) (interface{}, error) {
		return jwtSecret, nil
	})
	if err != nil {
		return nil, err
	}

	if claims, ok := token.Claims.(*Claims); ok && token.Valid {
		return claims, nil
	}

	return nil, errors.New("invalid token")
}

func RefreshAccessToken(refreshToken string) (string, int64, error) {
	claims, err := ValidateToken(refreshToken)
	if err != nil {
		return "", 0, err
	}

	if claims.Type != "refresh" {
		return "", 0, errors.New("invalid token type")
	}

	return GenerateToken(claims.UserID, claims.Username)
}

func Middleware() gin.HandlerFunc {
	return func(c *gin.Context) {
		authHeader := c.GetHeader("Authorization")
		if authHeader == "" {
			c.JSON(http.StatusUnauthorized, gin.H{"error": "missing authorization header"})
			c.Abort()
			return
		}

		tokenString := authHeader
		if len(authHeader) > 7 && authHeader[:7] == "Bearer " {
			tokenString = authHeader[7:]
		}

		claims, err := ValidateToken(tokenString)
		if err != nil {
			c.JSON(http.StatusUnauthorized, gin.H{"error": "invalid token"})
			c.Abort()
			return
		}

		if claims.UserID == 0 || claims.Username == "" {
			c.JSON(http.StatusUnauthorized, gin.H{"error": "invalid claims"})
			c.Abort()
			return
		}

		c.Set(TokenCtxKey, claims.UserID)
		c.Set(UsernameCtxKey, claims.Username)
		c.Next()
	}
}

func GetUserID(c *gin.Context) int64 {
	if v, exists := c.Get(TokenCtxKey); exists {
		return v.(int64)
	}
	return 0
}

func GetUsername(c *gin.Context) string {
	if v, exists := c.Get(UsernameCtxKey); exists {
		return v.(string)
	}
	return ""
}
