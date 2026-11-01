# Coupon validation endpoint

## Issue

Define a new Items endpoint that accepts a coupon code and returns whether it is
valid and its percentage discount. The first version uses active state, validity
dates, PostgreSQL storage, seed data, and a POST validation operation.

## Files

- [Coupon endpoint advice](./2026-11-01-coupon-endpoint-advice.md) — selected
  endpoint shape, validation rules, boundary warning, and workflow observation.

## Status

Advice completed. The user selected Items ownership, date-aware database-backed
coupons, and a POST validation operation. Project documentation now supports
default direct delivery and opt-in specification-driven delivery. Coupon
implementation was not authorized.
