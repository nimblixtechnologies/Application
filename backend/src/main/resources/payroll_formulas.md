# Payroll Deductions (India) - Simplified

This system applies simplified, commonly used formulas for Indian payroll. Values are calculated per month during payroll processing.

PF (Employee EPF):
- Base: Basic + Dearness Allowance (DA)
- Wage ceiling: 15,000
- Rate: 12% of min(Base, 15,000)
- Formula: PF = 12% × min(Basic + DA, 15000)

Professional Tax (PT) (generic slab):
- If Gross ≤ 7,500 → PT = 0
- If 7,501–10,000 → PT = 175
- If > 10,000 → PT = 200

ESI (Employee contribution, simplified):
- Applicability threshold: Gross ≤ 21,000
- Rate: 0.75% of Gross
- Formula: ESI = 0.75% × Gross if Gross ≤ 21,000, else 0

Notes:
- Gross is the sum of all non-deduction components.
- These are simplified rules for demonstration; actual rates/slabs vary by state and are subject to change.
