# Roometrix - API Reference

This document describes all REST API endpoints in the Roometrix application.

---

## Table of Contents

1. [Authentication](#authentication)
2. [Sensor Data API](#sensor-data-api)
3. [Room API](#room-api)
4. [Alert API](#alert-api)
5. [Health Score API](#health-score-api)
6. [Index API](#index-api)
7. [Cart API](#cart-api)
8. [User API](#user-api)
9. [Admin API](#admin-api)

---

## Base URL

```
http://localhost:8080
```

## Authentication

Most API endpoints require authentication via session cookie. Login via `/login` to obtain a session.

---

## Sensor Data API

Base path: `/api/sensor-data`

### Get Combined Metrics

Retrieves normalized sensor data for multi-line chart visualization.

```http
GET /api/sensor-data/{deviceId}/combined-metrics?period=24h
```

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `deviceId` | path | Yes | Device ID |
| `period` | query | No | Time period: `24h`, `7d`, `30d` (default: `24h`) |

**Response:**
```json
{
  "success": true,
  "deviceId": 101,
  "period": "24h",
  "labels": ["2025-12-15 08:00", "2025-12-15 09:00"],
  "datasets": [
    {"label": "Temperature", "data": [22.5, 22.8], "color": "#1565C0", "unit": "°C"}
  ],
  "statistics": {"temperature": {"min": 20.1, "max": 24.5, "avg": 22.3}}
}
```

---

### Get Distribution Data

```http
GET /api/sensor-data/{deviceId}/distribution
```

---

### Get Correlation Data

```http
GET /api/sensor-data/{deviceId}/correlation
```

---

### Get Predictive Data

```http
GET /api/sensor-data/{deviceId}/predictive
```

---

### Get Forecast Data

```http
GET /api/sensor-data/{deviceId}/forecast
```

---

### Get Occupancy Heatmap

```http
GET /api/sensor-data/rooms/occupancy-heatmap
```

**Response:**
```json
{
  "success": true,
  "serverTime": "2025-12-15T10:30:00",
  "rooms": [
    {"roomId": 1, "roomName": "Room 101", "occupancy": 15, "maxCapacity": 30, "utilizationPercent": 50}
  ],
  "dataStatus": {"overall": "green", "fresh": 5, "stale": 1, "offline": 0, "total": 6}
}
```

---

### External Data Endpoint (IoT Devices)

```http
POST /api/sensor-data/external
Headers: X-Device-Id, X-Serial-Number
```

**Request Body:**
```json
{"temperature": 22.5, "humidity": 45.0, "co2": 450, "noise": 42.0, "tvoc": 200, "occupancy": 15}
```

---

## Room API

Base path: `/api`

### Get User Rooms

```http
GET /api/user/rooms
```

**Response:**
```json
{
  "success": true,
  "rooms": [{"id": 1, "roomNumber": "101", "floor": 1, "capacity": 30, "deviceCount": 2}],
  "totalRooms": 3
}
```

---

### Get Room Latest Data

```http
GET /api/sensor-data/room/{roomId}/latest
```

---

### Get Room Time Series

```http
GET /api/sensor-data/room/{roomId}/time-series?period=7d&metric=all
```

---

### Update Room Occupancy

```http
POST /api/sensor-data/room/{roomId}/occupancy
Body: {"occupancy": 0}
```

---

## Alert API

Base path: `/api/alerts`

### Get Active Alerts

```http
GET /api/alerts/active
```

**Response:**
```json
{
  "success": true,
  "alerts": [
    {"id": 1, "roomId": 1, "alertType": "TEMPERATURE_HIGH", "severity": "warning", "timestamp": "2025-12-15T10:30:00"}
  ],
  "counts": {"critical": 1, "warning": 3, "info": 2}
}
```

---

### Get Alert History

```http
GET /api/alerts/history?hours=24
```

---

### Get Alerts by Severity

```http
GET /api/alerts/by-severity/{severity}
```

---

### Get Room Alerts

```http
GET /api/alerts/room/{roomId}
```

---

### Resolve Alert

```http
POST /api/alerts/{alertId}/resolve
```

---

### Get Alert Counts

```http
GET /api/alerts/counts
```

---

## Health Score API

Base path: `/api/health-score`

### Get Room Health Score

```http
GET /api/health-score/room/{roomId}
```

**Response:**
```json
{"success": true, "score": 85, "label": "Good", "comfortIndex": 78.5, "safetyIndex": 92.0}
```

---

### Get Device Health Score

```http
GET /api/health-score/device/{deviceId}
```

---

## Index API

Base path: `/api/indices`

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/indices/latest` | GET | Get latest indices |
| `/api/indices/room/{roomId}/latest` | GET | Get room latest index |
| `/api/indices/history` | GET | Get index history |
| `/api/indices/room/{roomId}/history` | GET | Get room index history |
| `/api/indices/statistics` | GET | Get index statistics |
| `/api/indices/calculate` | POST | Calculate index from values |

---

## Cart API

Base path: `/api/cart`

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/cart` | GET | Get cart contents |
| `/api/cart/add` | POST | Add item to cart |
| `/api/cart/update` | PUT | Update cart item quantity |
| `/api/cart/remove/{productId}` | DELETE | Remove item from cart |
| `/api/cart/clear` | DELETE | Clear entire cart |

---

## User API

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/login` | POST | User login |
| `/register` | POST | User registration |
| `/password/reset-request` | POST | Request password reset |
| `/password/reset` | POST | Reset password with token |

---

## Admin API

### Products
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/admin/products` | GET | List all products |
| `/admin/products/create` | POST | Create product |
| `/admin/products/update` | POST | Update product |
| `/admin/products/delete` | POST | Delete product |
| `/admin/products/toggle` | POST | Toggle product active status |

### Subscription Plans
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/admin/subscription-plans` | GET | List all plans |
| `/admin/subscription-plans/create` | POST | Create plan |
| `/admin/subscription-plans/update` | POST | Update plan |
| `/admin/subscription-plans/delete` | POST | Delete plan |

### Support Tickets
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/admin/support-tickets` | GET | List all tickets |
| `/admin/support-tickets/{id}/status` | POST | Update ticket status |
| `/admin/support-tickets/{id}/respond` | POST | Add response to ticket |

---

## Error Responses

```json
{"success": false, "message": "Error description", "error": "ERROR_CODE"}
```

### HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | Success |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 500 | Internal Server Error |

