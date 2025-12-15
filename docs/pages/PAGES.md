# Roometrix - Page Documentation

This document describes all web pages in the Roometrix application.

---

## Table of Contents

1. [Public Pages](#public-pages)
2. [Authentication Pages](#authentication-pages)
3. [Dashboard Pages](#dashboard-pages)
4. [User Pages](#user-pages)
5. [Shop Pages](#shop-pages)
6. [Admin Pages](#admin-pages)
7. [Legal Pages](#legal-pages)

---

## Public Pages

### Home Page (`/`)
**Template:** `public/index.html`

Landing page for the Roometrix platform.

| Feature | Description |
|---------|-------------|
| Hero Section | Main value proposition with CTA |
| Features | Key platform features overview |
| Testimonials | Customer reviews with hover effects |
| Pricing Preview | Quick view of subscription plans |
| Contact CTA | Call-to-action for inquiries |

---

### About Page (`/pages/about`)
**Template:** `public/about.html`

Company information and mission statement.

| Section | Content |
|---------|---------|
| Mission | Company goals and vision |
| Team | Team member profiles |
| History | Company timeline |
| Values | Core company values |

---

### Contact Page (`/pages/contact`)
**Template:** `public/contact.html`

Contact form and company contact information.

| Feature | Description |
|---------|-------------|
| Contact Form | Name, email, subject, message fields |
| Contact Info | Address, phone, email |
| Map | Location map (optional) |
| Business Hours | Operating hours |

---

### FAQ Page (`/pages/faq`)
**Template:** `public/faq.html`

Frequently asked questions with expandable answers.

| Category | Topics |
|----------|--------|
| General | Account, pricing, features |
| Technical | Device setup, troubleshooting |
| Billing | Payments, subscriptions |

---

### Pricing Page (`/pages/pricing`)
**Template:** `public/pricing.html`

Subscription plans and pricing details.

| Plan | Features |
|------|----------|
| Free | Basic monitoring, 2 devices |
| Professional | Advanced analytics, 10 devices |
| Enterprise | Full features, unlimited devices |

---

### Demo Page (`/pages/demo`)
**Template:** `public/demo.html`

Interactive demo of the monitoring system.

---

### Public Store (`/pages/store`)
**Template:** `public/store.html`

Public-facing device store preview.

---

## Authentication Pages

### Login Page (`/login`)
**Template:** `auth/login.html`

User authentication page.

| Field | Validation |
|-------|------------|
| Email/Username | Required |
| Password | Required |
| Remember Me | Optional checkbox |

**Features:**
- Login attempt tracking
- Account lockout after failed attempts
- Password reset link
- Registration link

---

### Dashboard Login (`/login-dashboard`)
**Template:** `auth/login-dashboard.html`

Alternative login page styled for dashboard access.

---

### Registration Page (`/register`)
**Template:** `auth/register.html`

New user registration.

| Field | Validation |
|-------|------------|
| Username | 3-50 chars, unique |
| Email | Valid format, unique |
| Password | Min 8 chars, complexity rules |
| Confirm Password | Must match password |

---

### Password Reset Request (`/password/reset-request`)
**Template:** `auth/reset-request.html`

Request password reset via email.

| Field | Description |
|-------|-------------|
| Email | Registered email address |

---

### Password Reset (`/password/reset`)
**Template:** `auth/password-reset.html`

Set new password using reset token.

| Field | Validation |
|-------|------------|
| New Password | Min 8 chars |
| Confirm Password | Must match |

---

## Dashboard Pages

### Real-Time Panel (`/pages/realtime-panel`)
**Template:** `dashboard/realtime-panel.html`

Live sensor monitoring dashboard.

```
┌─────────────────────────────────────────────────────┐
│  Room Selector    │    Current Time    │  Refresh  │
├───────────────────┼────────────────────┼───────────┤
│                                                     │
│   ┌─────┐ ┌─────┐ ┌─────┐ ┌─────┐ ┌─────┐ ┌─────┐ │
│   │Temp │ │Humid│ │ CO₂ │ │Noise│ │TVOC │ │ Occ │ │
│   │22°C │ │ 45% │ │450pp│ │42dB │ │200pp│ │ 15  │ │
│   └─────┘ └─────┘ └─────┘ └─────┘ └─────┘ └─────┘ │
│                                                     │
│   [Live Chart - Last 30 minutes]                   │
│                                                     │
│   [Active Alerts Panel]                            │
└─────────────────────────────────────────────────────┘
```

**Features:**
- Auto-refresh every 10 seconds
- Room selector dropdown
- Metric cards with status indicators
- Live updating chart
- Alert notifications

---

### Time Trends (`/pages/time-trends`)
**Template:** `dashboard/time-trends.html`

Historical data visualization with period selection.

| Period | Data Points |
|--------|-------------|
| 24h | Hourly averages |
| 7d | Daily averages |
| 30d | Daily averages |

**Charts:**
- Temperature trend
- Humidity trend
- CO₂ trend
- Noise trend
- TVOC trend
- Occupancy trend

---

### Combined Metrics (`/pages/combined-metrics`)
**Template:** `dashboard/combined-metrics.html`

Multi-metric overlay chart for correlation analysis.

**Features:**
- Normalized data display
- Metric toggle controls
- Period selection
- Statistics summary

---

### Distribution Analysis (`/pages/distribution`)
**Template:** `dashboard/distribution.html`

Statistical distribution histograms.

**Histograms:**
- Temperature distribution
- Humidity distribution
- CO₂ distribution
- Noise distribution

---

### Correlation Analysis (`/pages/correlation`)
**Template:** `dashboard/correlation.html`

Metric correlation visualization.

**Features:**
- Correlation matrix heatmap
- Scatter plot explorer
- Metric pair selection

---

### Occupancy Heatmap (`/pages/occupancy-heatmap`)
**Template:** `dashboard/occupancy-heatmap.html`

Room occupancy patterns visualization.

```
        Mon  Tue  Wed  Thu  Fri  Sat  Sun
 8:00   ▓▓▓  ▓▓▓  ▓▓▓  ▓▓▓  ▓▓▓  ░░░  ░░░
 9:00   ███  ███  ███  ███  ███  ░░░  ░░░
10:00   ███  ███  ███  ███  ███  ▓▓▓  ░░░
...
```

---

### Occupancy Summary (`/pages/occupancy-summary`)
**Template:** `dashboard/occupancy-summary.html`

Detailed occupancy statistics.

| Metric | Description |
|--------|-------------|
| Peak Hours | Busiest times |
| Average Occupancy | Mean over period |
| Utilization | % of capacity used |

---

### Active Alerts (`/pages/active-alerts`)
**Template:** `dashboard/active-alerts.html`

Current alert management dashboard.

| Severity | Color | Description |
|----------|-------|-------------|
| Critical | Red | Immediate action required |
| Warning | Orange | Attention needed |
| Info | Blue | Informational |

**Features:**
- Filter by severity
- Filter by room
- Resolve alerts
- Alert history

---

### Threshold Events (`/pages/threshold-events`)
**Template:** `dashboard/threshold-events.html`

Historical threshold violation tracking.

---

### Predictive Analytics (`/pages/predictive-analytics`)
**Template:** `dashboard/predictive-analytics.html`

AI-powered predictions for comfort and safety indices.

---

### Forecast (`/pages/forecast`)
**Template:** `dashboard/forecast.html`

24-hour environmental forecast.

---

### Recommendations (`/pages/recommendations`)
**Template:** `dashboard/recommendations.html`

AI-generated improvement recommendations.

---

## User Pages

### User Settings (`/pages/user-settings`)
**Template:** `user/user-settings.html`

User profile and preference management.

**Tabs:**
- Profile (name, email, avatar)
- Preferences (units, timezone)
- Notifications (email, push)
- Security (password change)

---

### Device Management (`/pages/device-management`)
**Template:** `user/device-management.html`

User's IoT device administration.

**Features:**
- Device list with status
- Add new device (serial number validation)
- Edit device details
- Remove device
- Assign to room

---

### Subscription Management (`/pages/subscription-management`)
**Template:** `user/subscription-management.html`

Subscription plan management.

**Features:**
- Current plan details
- Upgrade/downgrade options
- Billing history
- Cancel subscription

---

### Billing Settings (`/pages/billing-settings`)
**Template:** `user/billing-settings.html`

Payment and billing configuration.

---

### Support Dashboard (`/pages/support`)
**Template:** `user/dashboard-support.html`

User support center.

---

### Support Tickets (`/pages/support-tickets`)
**Template:** `user/support-tickets.html`

User's support ticket management.

---

### Feedback (`/pages/feedback`)
**Template:** `user/feedback.html`

Submit feedback and suggestions.

---

## Shop Pages

### Device Store (`/pages/store`)
**Template:** `shop/store-dashboard.html`

Product catalog with filtering and search.

**Features:**
- Product grid/list view
- Category filtering
- Price sorting
- Add to cart

---

### Subscription Plans (`/pages/subscription-plans`)
**Template:** `shop/subscription-plans.html`

Subscription plan selection.

---

### Product Details (`/pages/product/{id}`)
**Template:** `shop/product-details.html`

Individual product information.

---

### Shopping Cart (`/pages/cart`)
**Template:** `shop/cart.html`

Cart management page.

**Features:**
- Item quantity adjustment
- Remove items
- Price summary
- Proceed to checkout

---

### Checkout (`/pages/checkout`)
**Template:** `shop/checkout.html`

Order checkout process.

**Steps:**
1. Shipping information
2. Payment method
3. Order review
4. Confirmation

---

### Order Confirmation (`/pages/order-confirmation`)
**Template:** `shop/order-confirmation.html`

Order success page with details.

---

## Admin Pages

### Admin Dashboard (`/admin/dashboard`)
**Template:** `admin/admin-dashboard.html`

Administrative overview.

**Widgets:**
- Total users count
- Active subscriptions
- Revenue summary
- Recent activity
- System alerts

---

### Admin Analytics (`/admin/analytics`)
**Template:** `admin/admin-analytics.html`

Business analytics and reporting.

---

### Product Management (`/admin/products`)
**Template:** `admin/admin-products.html`

Product CRUD operations.

---

### Subscription Plans Management (`/admin/subscription-plans`)
**Template:** `admin/admin-subscription-plans.html`

Plan configuration and management.

---

### Support Tickets (`/admin/support-tickets`)
**Template:** `admin/admin-support-tickets.html`

All user support tickets.

---

### Feedback Management (`/admin/feedback`)
**Template:** `admin/admin-feedback.html`

User feedback review.

---

### FAQ Editor (`/admin/faq-editor`)
**Template:** `admin/admin-faq-editor.html`

FAQ content management.

---

### Notifications (`/admin/notifications`)
**Template:** `admin/admin-notifications.html`

System notification management.

---

### Promotions (`/admin/promotions`)
**Template:** `admin/admin-promotions.html`

Discount and promotion management.

---

## Legal Pages

### Terms of Service (`/pages/terms`)
**Template:** `legal/terms.html`

Terms and conditions.

---

### Privacy Policy (`/pages/privacy`)
**Template:** `legal/privacy.html`

Data privacy policy.

---

### Cookie Policy (`/pages/cookies`)
**Template:** `legal/cookies.html`

Cookie usage policy.

---

### Refund Policy (`/pages/refund`)
**Template:** `legal/refund.html`

Refund and return policy.

---

### Warranty (`/pages/warranty`)
**Template:** `legal/warranty.html`

Product warranty information.

