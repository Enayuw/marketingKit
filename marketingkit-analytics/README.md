# Marketing Kit Analytics

Marketing Kit Analytics module provides data collection, processing and storage functionality.

## Service List

### mk-tracking
- **Function**: Data collection and tracking SDK
- **Type**: Java Library
- **Purpose**: Provides data tracking and monitoring functionality for applications
- **Documentation**: [mk-tracking/README.md](mk-tracking/README.md)

### mk-data-ingestion
- **Function**: Data ingestion and storage system
- **类型**: SQL Scripts + Documentation
- **Purpose**: Consumes data from Kafka and stores it in Doris database
- **Documentation**: [mk-data-ingestion/README.md](mk-data-ingestion/README.md)

## Project Structure

```
marketingkit/                        # Marketing platform system operation tools collection
    ├──marketingkit-analytics/       # Marketing platform data analytics services collection
        ├── mk-tracking/             # Data collection SDK
        │   ├── src/main/java/       # Java source code
        │   ├── src/main/resources/  # Configuration files
        │   ├── pom.xml              # Maven configuration
        │   └── README.md            # Detailed documentation
        ├── mk-data-ingestion/       # Data ingestion system
        │   ├── sql/                 # SQL scripts
        │   ├── docs/                # Deployment and monitoring documentation
        │   └── README.md            # Detailed documentation
        └── pom.xml                  # Parent Maven configuration
```

## Data Flow

```
Application → mk-tracking → Kafka → mk-data-ingestion → Doris
```
