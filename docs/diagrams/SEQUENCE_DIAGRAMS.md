# Roometrix - Sequence Diagrams

This document contains sequence diagrams for key system flows in the Roometrix application.

---

## Table of Contents

1. [User Authentication](#user-authentication)
2. [Sensor Data Flow](#sensor-data-flow)
3. [Real-Time Dashboard](#real-time-dashboard)
4. [Alert System](#alert-system)
5. [Shopping Cart & Checkout](#shopping-cart--checkout)
6. [Device Registration](#device-registration)
7. [Subscription Management](#subscription-management)

---

## User Authentication

### Login Flow

```
┌──────┐          ┌──────────────┐          ┌─────────────┐          ┌────────────┐
│Client│          │UserController│          │ UserService │          │UserRepo    │
└──┬───┘          └──────┬───────┘          └──────┬──────┘          └─────┬──────┘
   │                     │                         │                       │
   │ POST /login         │                         │                       │
   │ (email, password)   │                         │                       │
   │────────────────────>│                         │                       │
   │                     │                         │                       │
   │                     │ findByEmail(email)      │                       │
   │                     │────────────────────────>│                       │
   │                     │                         │                       │
   │                     │                         │ findByEmail(email)    │
   │                     │                         │──────────────────────>│
   │                     │                         │                       │
   │                     │                         │      User             │
   │                     │                         │<──────────────────────│
   │                     │                         │                       │
   │                     │        User             │                       │
   │                     │<────────────────────────│                       │
   │                     │                         │                       │
   │                     │ Verify password         │                       │
   │                     │ (BCrypt.matches)        │                       │
   │                     │                         │                       │
   │                     │ Create session          │                       │
   │                     │ Set "loggedInUser"      │                       │
   │                     │                         │                       │
   │  Redirect /pages/   │                         │                       │
   │  realtime-panel     │                         │                       │
   │<────────────────────│                         │                       │
   │                     │                         │                       │
```

### Registration Flow

```
┌──────┐          ┌──────────────┐          ┌─────────────┐          ┌────────────┐
│Client│          │UserController│          │ UserService │          │UserRepo    │
└──┬───┘          └──────┬───────┘          └──────┬──────┘          └─────┬──────┘
   │                     │                         │                       │
   │ POST /register      │                         │                       │
   │ (user data)         │                         │                       │
   │────────────────────>│                         │                       │
   │                     │                         │                       │
   │                     │ Validate input          │                       │
   │                     │                         │                       │
   │                     │ Check email exists      │                       │
   │                     │────────────────────────>│                       │
   │                     │                         │                       │
   │                     │                         │ findByEmail()         │
   │                     │                         │──────────────────────>│
   │                     │                         │       null            │
   │                     │                         │<──────────────────────│
   │                     │                         │                       │
   │                     │ saveUser(user)          │                       │
   │                     │────────────────────────>│                       │
   │                     │                         │                       │
   │                     │                         │ Encode password       │
   │                     │                         │ (BCrypt)              │
   │                     │                         │                       │
   │                     │                         │ save(user)            │
   │                     │                         │──────────────────────>│
   │                     │                         │       User            │
   │                     │                         │<──────────────────────│
   │                     │       User              │                       │
   │                     │<────────────────────────│                       │
   │                     │                         │                       │
   │ Redirect /login     │                         │                       │
   │ (success message)   │                         │                       │
   │<────────────────────│                         │                       │
```

---

## Sensor Data Flow

### IoT Device Data Push

```
┌─────────┐      ┌────────────────────┐      ┌─────────────────┐      ┌──────────────┐
│IoT      │      │ExternalData        │      │SensorData       │      │SensorData    │
│Device   │      │Controller          │      │Service          │      │Repository    │
└────┬────┘      └─────────┬──────────┘      └────────┬────────┘      └──────┬───────┘
     │                     │                          │                      │
     │ POST /api/sensor-   │                          │                      │
     │ data/external       │                          │                      │
     │ Headers:            │                          │                      │
     │ X-Device-Id         │                          │                      │
     │ X-Serial-Number     │                          │                      │
     │ Body: sensor values │                          │                      │
     │────────────────────>│                          │                      │
     │                     │                          │                      │
     │                     │ Validate credentials     │                      │
     │                     │ (deviceId + serial)      │                      │
     │                     │                          │                      │
     │                     │ Save sensor data         │                      │
     │                     │─────────────────────────>│                      │
     │                     │                          │                      │
     │                     │                          │ Create SensorData    │
     │                     │                          │ entity               │
     │                     │                          │                      │
     │                     │                          │ save(sensorData)     │
     │                     │                          │─────────────────────>│
     │                     │                          │      SensorData      │
     │                     │                          │<─────────────────────│
     │                     │                          │                      │
     │                     │       Success            │                      │
     │                     │<─────────────────────────│                      │
     │                     │                          │                      │
     │  200 OK             │                          │                      │
     │  {success: true}    │                          │                      │
     │<────────────────────│                          │                      │
```

### Alert Generation (Scheduled)

```
┌─────────────────┐      ┌─────────────┐      ┌──────────────┐      ┌─────────────┐
│AlertScheduler   │      │AlertService │      │SensorData    │      │AlertRepo    │
│Service          │      │             │      │Repository    │      │             │
└────────┬────────┘      └──────┬──────┘      └──────┬───────┘      └──────┬──────┘
         │                      │                    │                     │
         │ @Scheduled           │                    │                     │
         │ (every 10 sec)       │                    │                     │
         │                      │                    │                     │
         │ For each room:       │                    │                     │
         │                      │                    │                     │
         │ Get recent readings  │                    │                     │
         │ (last 30 seconds)    │                    │                     │
         │─────────────────────────────────────────>│                     │
         │                      │                    │                     │
         │      List<SensorData>│                    │                     │
         │<─────────────────────────────────────────│                     │
         │                      │                    │                     │
         │ Check thresholds     │                    │                     │
         │ (sustained violation)│                    │                     │
         │                      │                    │                     │
         │ If threshold exceeded│                    │                     │
         │ createAlert()        │                    │                     │
         │─────────────────────>│                    │                     │
         │                      │                    │                     │
         │                      │ Check existing     │                     │
         │                      │ unresolved alert   │                     │
         │                      │────────────────────────────────────────>│
         │                      │                    │                     │
         │                      │ If none exists:    │                     │
         │                      │ save(new Alert)    │                     │
         │                      │────────────────────────────────────────>│
         │                      │                    │      Alert          │
         │                      │<────────────────────────────────────────│
         │                      │                    │                     │
         │ If back to normal:   │                    │                     │
         │ resolveAlert()       │                    │                     │
         │─────────────────────>│                    │                     │
         │                      │                    │                     │
         │                      │ Update alert       │                     │
         │                      │ resolved=true      │                     │
         │                      │────────────────────────────────────────>│
```

---

## Real-Time Dashboard

### Dashboard Load & Auto-Refresh

```
┌──────┐      ┌─────────────────┐      ┌─────────────────┐      ┌──────────────┐
│Browser│     │DashboardController│    │SensorDataService│      │SensorDataRepo│
└───┬───┘     └────────┬─────────┘     └────────┬────────┘      └──────┬───────┘
    │                  │                        │                      │
    │ GET /pages/      │                        │                      │
    │ realtime-panel   │                        │                      │
    │─────────────────>│                        │                      │
    │                  │                        │                      │
    │                  │ Get user from session  │                      │
    │                  │                        │                      │
    │                  │ Get user device IDs    │                      │
    │                  │───────────────────────>│                      │
    │                  │                        │                      │
    │                  │ getLatestSensorData    │                      │
    │                  │ ForDevices(deviceIds)  │                      │
    │                  │───────────────────────>│                      │
    │                  │                        │                      │
    │                  │                        │ findLatestByDeviceIds│
    │                  │                        │─────────────────────>│
    │                  │                        │     SensorData       │
    │                  │                        │<─────────────────────│
    │                  │      SensorData        │                      │
    │                  │<───────────────────────│                      │
    │                  │                        │                      │
    │  HTML page with  │                        │                      │
    │  initial data    │                        │                      │
    │<─────────────────│                        │                      │
    │                  │                        │                      │
    │ [JavaScript auto-refresh every 10s]       │                      │
    │                  │                        │                      │
    │ GET /pages/api/  │                        │                      │
    │ latest-sensor-   │                        │                      │
    │ data             │                        │                      │
    │─────────────────>│                        │                      │
    │                  │                        │                      │
    │  JSON response   │                        │                      │
    │  {temperature,   │                        │                      │
    │   humidity, ...} │                        │                      │
    │<─────────────────│                        │                      │
    │                  │                        │                      │
    │ Update UI        │                        │                      │
```

---

## Alert System

### View & Resolve Alerts

```
┌──────┐          ┌───────────────┐          ┌─────────────┐          ┌───────────┐
│Client│          │AlertController│          │AlertService │          │AlertRepo  │
└──┬───┘          └───────┬───────┘          └──────┬──────┘          └─────┬─────┘
   │                      │                         │                       │
   │ GET /api/alerts/     │                         │                       │
   │ active               │                         │                       │
   │─────────────────────>│                         │                       │
   │                      │                         │                       │
   │                      │ Get user room IDs       │                       │
   │                      │                         │                       │
   │                      │ getUnresolvedAlerts     │                       │
   │                      │ ByRooms(roomIds)        │                       │
   │                      │────────────────────────>│                       │
   │                      │                         │                       │
   │                      │                         │ findByRoomIdIn        │
   │                      │                         │ AndResolvedFalse      │
   │                      │                         │──────────────────────>│
   │                      │                         │    List<Alert>        │
   │                      │                         │<──────────────────────│
   │                      │                         │                       │
   │                      │     List<Alert>         │                       │
   │                      │<────────────────────────│                       │
   │                      │                         │                       │
   │                      │ countAlertsBySeverity   │                       │
   │                      │ ForRooms(roomIds)       │                       │
   │                      │────────────────────────>│                       │
   │                      │     Map<severity,count> │                       │
   │                      │<────────────────────────│                       │
   │                      │                         │                       │
   │  {alerts, counts}    │                         │                       │
   │<─────────────────────│                         │                       │
   │                      │                         │                       │
   │                      │                         │                       │
   │ POST /api/alerts/    │                         │                       │
   │ {alertId}/resolve    │                         │                       │
   │─────────────────────>│                         │                       │
   │                      │                         │                       │
   │                      │ resolveAlert(alertId)   │                       │
   │                      │────────────────────────>│                       │
   │                      │                         │                       │
   │                      │                         │ findById(alertId)     │
   │                      │                         │──────────────────────>│
   │                      │                         │      Alert            │
   │                      │                         │<──────────────────────│
   │                      │                         │                       │
   │                      │                         │ Set resolved=true     │
   │                      │                         │ Set resolvedAt=now    │
   │                      │                         │                       │
   │                      │                         │ save(alert)           │
   │                      │                         │──────────────────────>│
   │                      │                         │      Alert            │
   │                      │                         │<──────────────────────│
   │                      │                         │                       │
   │                      │      Alert              │                       │
   │                      │<────────────────────────│                       │
   │                      │                         │                       │
   │  {success: true}     │                         │                       │
   │<─────────────────────│                         │                       │
```

---

## Shopping Cart & Checkout

### Add to Cart Flow

```
┌──────┐          ┌───────────────┐          ┌─────────────┐
│Client│          │CartApiController│        │  Session    │
└──┬───┘          └───────┬───────┘          └──────┬──────┘
   │                      │                         │
   │ POST /api/cart/add   │                         │
   │ {productId, qty}     │                         │
   │─────────────────────>│                         │
   │                      │                         │
   │                      │ Get cart from session   │
   │                      │────────────────────────>│
   │                      │                         │
   │                      │   List<CartItem>        │
   │                      │<────────────────────────│
   │                      │                         │
   │                      │ Find or create item     │
   │                      │ Update quantity         │
   │                      │                         │
   │                      │ Save cart to session    │
   │                      │────────────────────────>│
   │                      │                         │
   │  {success: true,     │                         │
   │   itemCount: 3}      │                         │
   │<─────────────────────│                         │
```

### Checkout Flow

```
┌──────┐      ┌─────────────────┐      ┌─────────────┐      ┌──────────────┐      ┌───────────────┐
│Client│      │CheckoutController│     │DeviceService│      │Subscription  │      │PdfInvoice     │
│      │      │                 │      │             │      │Service       │      │Service        │
└──┬───┘      └────────┬────────┘      └──────┬──────┘      └──────┬───────┘      └───────┬───────┘
   │                   │                      │                    │                      │
   │ GET /pages/       │                      │                    │                      │
   │ checkout          │                      │                    │                      │
   │──────────────────>│                      │                    │                      │
   │                   │                      │                    │                      │
   │  Checkout page    │                      │                    │                      │
   │  with cart items  │                      │                    │                      │
   │<──────────────────│                      │                    │                      │
   │                   │                      │                    │                      │
   │ POST /pages/      │                      │                    │                      │
   │ checkout/         │                      │                    │                      │
   │ place-order       │                      │                    │                      │
   │ (form data)       │                      │                    │                      │
   │──────────────────>│                      │                    │                      │
   │                   │                      │                    │                      │
   │                   │ Validate cart        │                    │                      │
   │                   │                      │                    │                      │
   │                   │ For each product:    │                    │                      │
   │                   │ Create device        │                    │                      │
   │                   │─────────────────────>│                    │                      │
   │                   │                      │                    │                      │
   │                   │                      │ Generate serial    │                      │
   │                   │                      │ Create device      │                      │
   │                   │                      │ Assign to user     │                      │
   │                   │                      │                    │                      │
   │                   │      Device          │                    │                      │
   │                   │<─────────────────────│                    │                      │
   │                   │                      │                    │                      │
   │                   │ For subscription:    │                    │                      │
   │                   │ Create/upgrade       │                    │                      │
   │                   │─────────────────────────────────────────>│                      │
   │                   │                      │                    │                      │
   │                   │     Subscription     │                    │                      │
   │                   │<─────────────────────────────────────────│                      │
   │                   │                      │                    │                      │
   │                   │ Generate invoice PDF │                    │                      │
   │                   │─────────────────────────────────────────────────────────────────>│
   │                   │                      │                    │                      │
   │                   │      byte[] pdf      │                    │                      │
   │                   │<─────────────────────────────────────────────────────────────────│
   │                   │                      │                    │                      │
   │                   │ Clear cart           │                    │                      │
   │                   │ Store order details  │                    │                      │
   │                   │                      │                    │                      │
   │ Redirect to       │                      │                    │                      │
   │ order-confirmation│                      │                    │                      │
   │<──────────────────│                      │                    │                      │
```

---

## Device Registration

### Register Existing Device

```
┌──────┐      ┌────────────────────┐      ┌─────────────┐      ┌──────────────┐      ┌───────────┐
│Client│      │DeviceManagement    │      │DeviceService│      │SerialNumber  │      │DeviceRepo │
│      │      │Controller          │      │             │      │Service       │      │           │
└──┬───┘      └─────────┬──────────┘      └──────┬──────┘      └──────┬───────┘      └─────┬─────┘
   │                    │                        │                    │                    │
   │ POST /pages/       │                        │                    │                    │
   │ device-management/ │                        │                    │                    │
   │ register           │                        │                    │                    │
   │ {serialNumber,     │                        │                    │                    │
   │  roomId}           │                        │                    │                    │
   │───────────────────>│                        │                    │                    │
   │                    │                        │                    │                    │
   │                    │ Validate serial format │                    │                    │
   │                    │───────────────────────────────────────────>│                    │
   │                    │                        │                    │                    │
   │                    │                        │ isValidFormat()    │                    │
   │                    │                        │    true/false      │                    │
   │                    │<───────────────────────────────────────────│                    │
   │                    │                        │                    │                    │
   │                    │ registerExistingDevice │                    │                    │
   │                    │───────────────────────>│                    │                    │
   │                    │                        │                    │                    │
   │                    │                        │ findBySerialNumber │                    │
   │                    │                        │───────────────────────────────────────>│
   │                    │                        │      Device        │                    │
   │                    │                        │<───────────────────────────────────────│
   │                    │                        │                    │                    │
   │                    │                        │ Set room           │                    │
   │                    │                        │ Set status         │                    │
   │                    │                        │ Assign subscription│                    │
   │                    │                        │                    │                    │
   │                    │                        │ save(device)       │                    │
   │                    │                        │───────────────────────────────────────>│
   │                    │                        │      Device        │                    │
   │                    │                        │<───────────────────────────────────────│
   │                    │                        │                    │                    │
   │                    │      Device            │                    │                    │
   │                    │<───────────────────────│                    │                    │
   │                    │                        │                    │                    │
   │ Redirect with      │                        │                    │                    │
   │ success message    │                        │                    │                    │
   │<───────────────────│                        │                    │                    │
```

---

## Subscription Management

### Change Subscription Plan

```
┌──────┐      ┌──────────────────┐      ┌───────────────────┐      ┌────────────┐
│Client│      │Subscription      │      │SubscriptionService│      │Subscription│
│      │      │Controller        │      │                   │      │Repository  │
└──┬───┘      └────────┬─────────┘      └─────────┬─────────┘      └──────┬─────┘
   │                   │                          │                       │
   │ POST /pages/      │                          │                       │
   │ subscription-     │                          │                       │
   │ management/change │                          │                       │
   │ {planId}          │                          │                       │
   │──────────────────>│                          │                       │
   │                   │                          │                       │
   │                   │ changePlan(user, planId) │                       │
   │                   │─────────────────────────>│                       │
   │                   │                          │                       │
   │                   │                          │ Get current plan      │
   │                   │                          │──────────────────────>│
   │                   │                          │    Subscription       │
   │                   │                          │<──────────────────────│
   │                   │                          │                       │
   │                   │                          │ Compare prices        │
   │                   │                          │ (upgrade/downgrade?)  │
   │                   │                          │                       │
   │                   │                          │ If upgrade:           │
   │                   │                          │ Apply immediately     │
   │                   │                          │                       │
   │                   │                          │ If downgrade:         │
   │                   │                          │ Schedule for end of   │
   │                   │                          │ billing period        │
   │                   │                          │                       │
   │                   │                          │ save(subscription)    │
   │                   │                          │──────────────────────>│
   │                   │                          │    Subscription       │
   │                   │                          │<──────────────────────│
   │                   │                          │                       │
   │                   │     Subscription         │                       │
   │                   │<─────────────────────────│                       │
   │                   │                          │                       │
   │ Redirect with     │                          │                       │
   │ success message   │                          │                       │
   │<──────────────────│                          │                       │
```

---

## Component Legend

```
┌─────────────────────────────────────────────────────────────────┐
│                        LEGEND                                    │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  ────────>    Synchronous call                                  │
│  - - - - ->   Asynchronous call                                 │
│  <────────    Return value                                      │
│                                                                  │
│  ┌──────┐     Actor (User/System)                               │
│  │      │                                                        │
│  └──────┘                                                        │
│                                                                  │
│  ┌──────────────┐                                               │
│  │ Controller   │  Spring MVC Controller                        │
│  └──────────────┘                                               │
│                                                                  │
│  ┌──────────────┐                                               │
│  │  Service     │  Business Logic Service                       │
│  └──────────────┘                                               │
│                                                                  │
│  ┌──────────────┐                                               │
│  │ Repository   │  JPA Repository                               │
│  └──────────────┘                                               │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

