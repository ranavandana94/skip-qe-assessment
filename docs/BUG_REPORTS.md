## BUG-001: Inconsistent createdAt timestamp precision across booking endpoints

**Severity:** Low  
**Priority:** P3 (proposed)  
**Status:** Observed — requires confirmation of expected API behavior  
**Component:** Booking REST API

### Steps to reproduce

1. Create an active courier.
2. Create a future shift with available capacity.
3. Create a booking using POST /api/bookings.
4. Retrieve the same booking using GET /api/bookings/{id}.
5. Compare the createdAt timestamps.

### Expected result

The booking creation and retrieval endpoints should return consistent timestamp values and precision for the same
persisted resource.

### Actual result

- POST response: 2026-12-16T14:14:07.361358640Z
- GET response: 2026-12-16T14:14:07.361359Z

The timestamp differs by 360 nanoseconds.

### Automation handling

Compare parsed timestamps using a maximum tolerance of one microsecond while maintaining strict assertions for other
booking fields.

### Recommendation

Normalize timestamp precision consistently across creation and retrieval responses, or document the expected precision
behavior in the API contract.

## BUG-002: Success notification temporarily obstructs Bookings navigation

- **Severity:** Low
- **Suggested priority:** P3
- **Category:** UI / Usability

### Environment

- Google Chrome 159
- macOS Ventura 13.7.8
- Browser viewport configured to 1440 × 900
- Headless execution

### Steps to reproduce

1. Navigate to the Shifts tab.
2. Select an available future shift.
3. Select an active courier.
4. Confirm the booking.
5. Immediately attempt to click the Bookings tab while the success notification is visible.

### Expected result

The success notification should not obstruct interaction with the primary navigation controls.

### Actual result

The success notification intercepts the click on the Bookings tab while the notification is visible.

### Evidence

Selenium throws `ElementClickInterceptedException`, identifying the notification element (`#notification`) as the
element intercepting the click.

### Suggested resolution

Position notifications so they do not overlap primary navigation controls.

### Automation workaround

Use an explicit wait for notification invisibility before navigating between tabs.