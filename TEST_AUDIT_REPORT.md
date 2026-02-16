# Test & Review Audit Report

## Scope covered
- Authentication flow (registration/login behavior at service level).
- Core transactions (deposit/withdraw invariants at service level).
- Build and automated unit test execution via Maven.
- Static code review for security, validation, and maintainability risks.

## Functional test results

### Passed checks
1. Registration hashes passwords before persistence.
2. Duplicate email registration is rejected.
3. Blocked accounts cannot log in.
4. Deposits increase balance and write transaction records.
5. Withdrawals are rejected when balance is insufficient.
6. Invalid withdrawal amounts (0 and negative) are rejected.

## Pros
- Clear separation of concerns across controller/service/repository layers.
- Transaction operations enforce key domain rules (positive amount, active account, balance checks).
- Password hashing is applied through `BCryptPasswordEncoder`.
- Role-based access control for admin routes exists in security configuration.

## Cons / Mistakes found
1. **Entity validation is mostly missing**
   - `@Valid` is used in controller registration, but model fields lack validation annotations (`@NotBlank`, `@Email`, `@Size`, etc.), which limits server-side form validation effectiveness.

2. **Money aggregates use floating-point (`Double`)**
   - Repository and service summary methods return `Double` for monetary totals; this can cause precision issues for financial values. `BigDecimal` should be used end-to-end.

3. **Potentially misleading security comment**
   - Security config comment says CSRF is disabled for simplicity, but CSRF token repository is configured (i.e., CSRF is enabled).

4. **Hard-coded log file path may break local runs**
   - Logging is configured to `/var/log/bank-app.log`; this path may be unwritable outside container/production environments.

5. **No protection against admin self-blocking (business-rule gap)**
   - Admin block endpoint/service does not guard against blocking privileged accounts or self-blocking scenarios.

## Recommendations
1. Add bean validation annotations to `Account` fields and surface field-level errors in templates.
2. Change all monetary aggregation queries and service return types from `Double` to `BigDecimal`.
3. Correct the CSRF comment (or behavior) to match actual configuration.
4. Move log path to environment-driven property with a safe default in development.
5. Add guardrails in admin account status operations (cannot block self/super-admin account).

