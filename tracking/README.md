# Perishable Food Inventory Tracking System

A real-time inventory tracking application that prevents food waste through statistical analysis and intelligent transfer recommendations.

## Overview

This system monitors perishable food products across multiple stores and uses statistical methods to:
- Track inventory levels and expiration dates in real-time
- Calculate sales velocity and demand patterns
- Identify fast-selling and slow-selling stores
- Generate alerts for products at risk of expiration
- Recommend optimal product transfers between stores

## Key Features

### 1. Statistical Analysis (No AI)
- **Sales Velocity Calculation**: Moving averages and standard deviation
- **Demand Scoring**: Trend analysis (accelerating, stable, decelerating)
- **Days of Stock**: Predictive calculations based on historical sales
- **Urgency Scoring**: Multi-factor analysis for transfer prioritization

### 2. Real-Time Monitoring
- Live inventory tracking across all stores
- Expiration alerts with severity levels (CRITICAL, HIGH, MEDIUM)
- Continuous sales recording and analysis

### 3. Transfer Recommendations
- Automatic identification of surplus and deficit stores
- Optimal quantity calculations
- Urgency-based prioritization
- Approval and execution workflow

### 4. Web Dashboard
- Modern, responsive web interface
- Real-time data updates every 30 seconds
- Visual analytics with charts and graphs
- One-click transfer approval and execution
- Mobile-friendly design

## Technology Stack

- **Backend**: Spring Boot 4.1.0
- **Database**: H2 (in-memory for development), PostgreSQL (production)
- **Frontend**: Vanilla JavaScript, HTML5, CSS3
- **Java Version**: 21
- **Build Tool**: Maven

## Getting Started

### Prerequisites
- Java 21 or higher
- Maven 3.x

### Running the Application

```bash
cd tracking
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

### Access the Application

- **Web Dashboard**: `http://localhost:8080/`
- **API Base URL**: `http://localhost:8080/api/`
- **H2 Console**: `http://localhost:8080/h2-console`

The dashboard provides:
- **Dashboard Tab**: Overview with key metrics and recent alerts
- **Alerts Tab**: All expiration alerts sorted by severity
- **Inventory Tab**: Complete inventory listing across all stores
- **Analytics Tab**: Sales velocity analysis with visual charts
- **Transfers Tab**: Transfer recommendations with approval workflow

### H2 Console (Database Browser)
Access the H2 console at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:trackingdb`
- Username: `sa`
- Password: (leave empty)

## API Documentation

### Products

#### Get All Products
```
GET /api/products
```

#### Get Product by ID
```
GET /api/products/{id}
```

#### Get Product by SKU
```
GET /api/products/sku/{sku}
```

#### Create Product
```
POST /api/products
Content-Type: application/json

{
  "name": "Fresh Sandwich",
  "sku": "SAND-001",
  "shelfLifeHours": 48,
  "category": "Ready-to-Eat"
}
```

### Stores

#### Get All Stores
```
GET /api/stores
```

#### Get Store by ID
```
GET /api/stores/{id}
```

#### Get Store by Code
```
GET /api/stores/code/{code}
```

#### Create Store
```
POST /api/stores
Content-Type: application/json

{
  "name": "Downtown Store",
  "location": "123 Main St",
  "code": "DT001",
  "contactNumber": "555-0101"
}
```

### Inventory

#### Get All Inventory
```
GET /api/inventory
```

#### Get Inventory by Store
```
GET /api/inventory/store/{storeId}
```

#### Get Inventory by Product
```
GET /api/inventory/product/{productId}
```

#### Add Inventory
```
POST /api/inventory
Content-Type: application/json

{
  "product": {"id": 1},
  "store": {"id": 1},
  "quantity": 100,
  "manufacturedAt": "2026-06-19T10:00:00",
  "expiresAt": "2026-06-21T10:00:00"
}
```

#### Update Inventory Quantity
```
PUT /api/inventory/{id}/quantity?quantity=50
```

### Sales

#### Record Sale
```
POST /api/sales
Content-Type: application/json

{
  "storeId": 1,
  "productId": 1,
  "quantity": 10
}
```

#### Get Sales by Store
```
GET /api/sales/store/{storeId}
```

#### Get Sales by Product
```
GET /api/sales/product/{productId}
```

#### Get Recent Sales
```
GET /api/sales/recent?days=7
```

### Alerts

#### Get All Expiration Alerts
```
GET /api/alerts
```

Returns alerts for products expiring within 48 hours with severity levels and recommended actions.

#### Get Alerts by Store
```
GET /api/alerts/store/{storeId}
```

#### Get Alerts by Severity
```
GET /api/alerts/severity/{severity}
```
Severity levels: `CRITICAL`, `HIGH`, `MEDIUM`

### Analytics

#### Get Sales Velocity
```
GET /api/analytics/velocity/store/{storeId}/product/{productId}?lookbackDays=7
```

Returns statistical analysis including:
- Average daily sales
- Standard deviation
- Current velocity
- Velocity trend (ACCELERATING, STABLE, DECELERATING)
- Days of stock remaining

#### Get All Store Velocities for a Product
```
GET /api/analytics/velocity/product/{productId}?lookbackDays=7
```

#### Get Demand Score
```
GET /api/analytics/demand/store/{storeId}/product/{productId}
```

### Transfer Recommendations

#### Generate Recommendations
```
POST /api/recommendations/generate
```

Analyzes all products and generates transfer recommendations based on:
- Sales velocity differences between stores
- Time to expiration
- Surplus/deficit analysis
- Demand trends

#### Get Pending Recommendations
```
GET /api/recommendations/pending
```

Returns recommendations sorted by urgency score.

#### Approve Recommendation
```
PUT /api/recommendations/{id}/approve
```

#### Execute Transfer
```
PUT /api/recommendations/{id}/execute
```

Executes the approved transfer by:
1. Reducing inventory at source store
2. Adding inventory to destination store
3. Prioritizing oldest stock (FIFO)

## Sample Data

The application initializes with sample data:

**Stores:**
- Downtown Store (DT001) - High traffic location
- Suburban Store (SB002) - Lower sales velocity
- Airport Store (AP003) - High sales velocity

**Products:**
- Fresh Sandwich (48h shelf life)
- Fruit Salad (24h shelf life)
- Dairy Yogurt (72h shelf life)

**Sample Sales Data:** 7 days of sales history for statistical analysis

## Statistical Methods Used

### Sales Velocity
- **Moving Average**: Average daily sales over lookback period
- **Standard Deviation**: Measure of sales variability
- **Trend Detection**: Compares recent 3-day velocity vs average

### Urgency Score Calculation
Multi-factor weighted formula:
- Expiry urgency (40%): Based on hours until expiration
- Demand difference (30%): High-demand vs low-demand stores
- Quantity factor (15%): Amount to be transferred
- Waste risk (15%): Current stock vs consumption rate

### Transfer Logic
1. Identifies stores with excess stock (days of stock > days to expiry)
2. Identifies stores with deficit (high velocity, low stock)
3. Calculates optimal transfer quantities
4. Ranks by urgency score

## Deployment to Render

See [DEPLOYMENT.md](DEPLOYMENT.md) for detailed instructions on deploying to Render.

Quick steps:
1. Push code to GitHub
2. Create PostgreSQL database on Render
3. Create web service and link to your repository
4. Set environment variables
5. Deploy!

The application is production-ready with environment-based configuration.

## Production Configuration

For MySQL in production, manually update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tracking_db
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
```

## Business Benefits

- **Reduces Food Waste**: Identifies at-risk inventory before expiration
- **Increases Profit**: Moves products to high-demand locations
- **Data-Driven Decisions**: Statistical analysis replaces guesswork
- **Real-Time Visibility**: Complete inventory tracking across all stores
- **Automated Recommendations**: No manual analysis required

## Future Enhancements

- Mobile app for store managers
- SMS/email alerts for critical expirations
- Historical trend visualization
- Seasonal demand adjustments
- Multi-location route optimization for transfers
- Integration with POS systems
