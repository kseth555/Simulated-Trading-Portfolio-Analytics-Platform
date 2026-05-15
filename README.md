# Simulated Trading & Portfolio Decision Support Platform

A production-grade Spring Boot backend for virtual stock trading simulation, portfolio management, and AI-powered investment decision support.

## 🎯 Purpose

This platform provides a comprehensive trading simulation environment with:
- **Virtual Trading** - Buy/sell securities with real market data
- **Portfolio Management** - Track holdings, valuations, and performance
- **Technical Analysis** - Calculate financial indicators (moving averages, volatility, Sharpe ratio)
- **Trading Strategies** - Rule-based recommendations with risk assessment
- **AI Insights** - Market news analysis with GPT-4 interpretation
- **Decision Support** - Unified recommendations from multiple data sources

---

## ✨ Key Features

### Trading & Portfolio
- Real-time buy/sell execution with quote locking
- Holdings tracking with cost basis and unrealized P&L
- Complete trade history and audit trail
- Cash balance management

### Market Data
- Real-time quotes from Upstox API
- 45-second TTL quote caching (cache-aside pattern)
- Scheduled refresh for frequently accessed symbols
- Historical quote storage

### Analytics Engine
- Moving Averages (20, 50, 200-day SMA)
- Volatility and maximum drawdown calculations
- Sharpe ratio for risk-adjusted returns
- Trend analysis and signal generation

### AI & News Integration
- Automated headline fetching from Google News RSS
- GPT-4 mini analysis for sentiment and impact
- Structured recommendation generation
- Topic relevance scoring

### Security & Control
- JWT stateless authentication (120-min expiration)
- Per-IP rate limiting (120 requests/minute)
- Input validation on all endpoints
- Global exception handling

---

## 🏗️ Architecture

### Layered Structure
```
Controllers (HTTP) → Services (Business Logic) → Repositories (Data Access) → Database
```

### 10 Modular Components

| Module | Purpose |
|--------|---------|
| **auth** | User registration, login, JWT token management |
| **account** | User profile and balance management |
| **portfolio** | Trading execution and holdings tracking |
| **marketdata** | Real-time quotes and caching |
| **analytics** | Technical indicators and metrics |
| **strategy** | Rule-based trading signals and recommendations |
| **newsai** | News aggregation and AI analysis |
| **aggregation** | Decision support combining all modules |
| **ratelimit** | Per-IP request throttling |
| **common** | Shared exceptions, enums, and utilities |

---

## 🛠️ Tech Stack

**Core**: Java 21, Spring Boot 3, Maven  
**Data**: PostgreSQL, Spring Data JPA, Hibernate  
**Security**: Spring Security, JJWT tokens, bcrypt  
**Performance**: Spring Cache (TTL), Spring Async, Spring Scheduling  
**External APIs**: Upstox (market data), OpenAI (GPT-4), Google News RSS  
**Monitoring**: Spring Actuator, SLF4J logging

---

## 📁 Project Structure

```
src/main/java/com/tradingsim/platform/
├── auth/                    (JWT, Spring Security)
├── account/                 (User management)
├── portfolio/              (Trading logic)
├── marketdata/             (Quote fetching & cache)
├── analytics/              (Technical indicators)
├── strategy/               (Trading signals)
├── newsai/                 (News & AI integration)
├── aggregation/            (Decision support)
├── ratelimit/              (Rate limiting filter)
├── config/                 (AppConfig, AsyncConfig, SecurityConfig)
└── common/                 (Exceptions, enums, utilities)

src/main/resources/
├── application.yml         (Production config)
├── application-local.yml   (H2 in-memory config)
└── static/                 (Frontend assets)
```

---

## 🔌 API Endpoints Summary

### Authentication
```
POST   /api/auth/signup              Register new user
POST   /api/auth/login               Login and get JWT token
```

### Portfolio Management
```
POST   /api/portfolio/buy            Execute buy order
POST   /api/portfolio/sell           Execute sell order
GET    /api/portfolio/{id}/summary   Holdings overview
```

### Market Data
```
GET    /api/market-data/price?symbol=AAPL        Current quote
GET    /api/market-data/history?symbol=AAPL      Historical data
```

### Analytics
```
GET    /api/analytics/{symbol}                    Full analytics report
GET    /api/analytics/{symbol}/moving-averages   MA indicators
GET    /api/analytics/{symbol}/volatility        Volatility metrics
```

### Strategy & Signals
```
GET    /api/strategy/{portfolioId}/evaluate?symbol=AAPL    Buy/sell/hold signal
GET    /api/strategy/{portfolioId}/portfolio-risk          Risk assessment
```

### News & AI
```
GET    /api/news-ai/insights?symbol=AAPL        Headlines + AI analysis
GET    /api/news-ai/headlines?symbol=AAPL       Headlines only
```

### Decision Support
```
GET    /api/decision-support/{portfolioId}?symbol=AAPL    Unified recommendation
```

---

## 🔒 Security

- **Authentication**: JWT tokens with HS256 signature
- **Authorization**: Role-based access control (USER, ADMIN)
- **Password**: bcrypt hashing via Spring Security
- **Rate Limiting**: 120 requests/minute per IP
- **Input Validation**: `@Valid` annotations on all DTOs
- **CORS**: Configurable cross-origin support

---

## 📊 Caching

- **Quote Cache**: 45-second TTL (cache-aside pattern)
- **Analytics Cache**: 1-hour TTL for calculation results
- **Scheduled Refresh**: Background jobs for popular symbols
- **Rate Limit Tracking**: 1-minute sliding window per IP

---

## 🚀 Quick Start

### Prerequisites
```
Java 21+, Maven 3.8.1+, PostgreSQL 12+ (or H2 for local dev)
```

### Installation

**1. Setup Database**
```bash
createdb trading_platform
createuser trading_user -P
# Enter password when prompted
```

**2. Configure Application**  
Edit `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/trading_platform
    username: trading_user
    password: your_password

app:
  jwt:
    secret: your-very-long-256-bit-secret-key-here
  market-data:
    upstox-api-key: your_key
  ai:
    openai-api-key: your_key
```

**3. Install & Run**
```bash
mvn clean install
mvn spring-boot:run
```

**4. Verify**
```bash
curl http://localhost:8080/actuator/health
```

---

## ▶️ Running the Application

### Maven
```bash
# Production (PostgreSQL)
mvn spring-boot:run

# Local development (H2 in-memory)
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### JAR
```bash
mvn clean package
java -jar target/trading-platform-0.0.1-SNAPSHOT.jar
```

### IDE (IntelliJ IDEA)
Right-click `TradingPlatformApplication.java` → Run

### Docker
```bash
docker build -t trading-platform .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/trading_platform \
  -e APP_JWT_SECRET=your-secret \
  trading-platform
```

---

## ⚙️ Configuration

### Key Settings (application.yml)
```yaml
server:
  port: 8080

spring:
  jpa:
    hibernate:
      ddl-auto: update              # Use 'validate' in production

app:
  jwt:
    expiration-minutes: 120
  market-data:
    cache-ttl-seconds: 45
  rate-limit:
    requests-per-minute: 120
```

### Profiles
- **Production** (`application.yml`): PostgreSQL, INFO logging
- **Local** (`application-local.yml`): H2 in-memory, DEBUG logging, H2 console at `/h2-console`

---

## 👨‍💻 Development

### Adding a New Endpoint

1. Create DTO in `module/dto/NewDTO.java`
2. Add service method in `module/service/NewService.java`
3. Add controller endpoint in `module/controller/NewController.java`
4. Write unit tests in `src/test/java/`

### Code Style Guidelines
- Use **camelCase** for methods/variables, **PascalCase** for classes
- Apply proper **Spring annotations** (@Service, @Repository, @RestController)
- Use **SLF4J** for logging (not System.out.println)
- Validate inputs with **@Valid** and **@Validated**
- Document complex business logic

### Enable SQL Logging (Debug)
```yaml
spring:
  jpa:
    show-sql: true
    properties:
      hibernate:
        format_sql: true
```

---

## 📊 Monitoring

### Actuator Endpoints
```bash
curl http://localhost:8080/actuator/health      # Health check
curl http://localhost:8080/actuator/info        # App info
curl http://localhost:8080/actuator/metrics     # Metrics
```

---

## 🚢 Production Deployment

**Pre-deployment Checklist:**
- ✅ Update JWT secret to strong random value
- ✅ Set `ddl-auto: validate` in JPA config
- ✅ Configure all API keys (OpenAI, Upstox)
- ✅ Enable HTTPS/TLS
- ✅ Set logging to WARN level
- ✅ Setup database backups
- ✅ Configure monitoring & alerting

### Environment Variables
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/trading_platform
SPRING_DATASOURCE_USERNAME=trading_user
SPRING_DATASOURCE_PASSWORD=secure_password
APP_JWT_SECRET=your-secret-key
APP_MARKET_DATA_UPSTOX_API_KEY=key
APP_AI_OPENAI_API_KEY=key
SPRING_PROFILES_ACTIVE=prod
```

---

## 📚 External Resources

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Spring Security](https://spring.io/projects/spring-security)
- [OpenAI API](https://platform.openai.com/)
- [Upstox API](https://upstox.com/developer/api)

---

## 📝 License

MIT License

**Last Updated**: May 16, 2026
