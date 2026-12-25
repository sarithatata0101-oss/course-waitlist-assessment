# Limitations and follow-up risks

- Data is lost on restart; no database or multi-instance coordination.
- Prerequisite changes are controlled by the caller; no identity or authorization integration.
- Ineligible waiters are retained indefinitely unless eventually eligible; no waitlist cancellation API.
- Changing a prerequisite does not itself trigger promotion; promotion happens on a drop or new enrollment request.
- IDs are raw case-sensitive strings; no external student registry.
- `synchronized` protects one JVM instance only.
