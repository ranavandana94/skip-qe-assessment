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

The booking creation and retrieval endpoints should return consistent timestamp values and precision for the same persisted resource.

### Actual result

- POST response: 2026-12-16T14:14:07.361358640Z
- GET response: 2026-12-16T14:14:07.361359Z

The timestamp differs by 360 nanoseconds.

### Automation handling

Compare parsed timestamps using a maximum tolerance of one microsecond while maintaining strict assertions for other booking fields.

### Recommendation

Normalize timestamp precision consistently across creation and retrieval responses, or document the expected precision behavior in the API contract.