# MEDICORE — Smart Medical Learning Platform

A dark-mode, full-stack Next.js + Supabase starter for a medical learning platform.

## Included in this release
- Responsive dark dashboard and navigation
- Supabase email/password sign-up and sign-in page
- Question bank UI: create MCQs, search, display explanations, remove questions
- Timed mock-exam flow (30-minute starter implementation)
- Pomodoro focus timer
- Study planner UI
- Flashcard review interface
- Performance dashboard (currently labelled demo data)
- Free / Premium membership page
- Supabase schema with RLS policies for profiles, questions, attempts, study sessions, flashcards and subscriptions
- Server-side authenticated question API route

## Requirements
- Node.js 20+
- Supabase project
- npm

## Run locally
1. Extract the archive.
2. Copy `.env.example` to `.env.local`.
3. Create a Supabase project at https://supabase.com.
4. In Supabase → SQL Editor, run `database/schema.sql`.
5. In Supabase → Project Settings → API, copy the Project URL and anon/public key into `.env.local`.
6. Run:
   ```bash
   npm install
   npm run dev
   ```
7. Open http://localhost:3000.

## First administrator
The schema creates every new account as `student`. Register an account using Supabase Auth, then promote your own user in the SQL editor after verifying the user UUID:
```sql
update public.profiles set role='admin' where id='YOUR_AUTH_USER_UUID';
```
Do not provide admin role assignment through a public signup form.

## Important implementation notes
This is a working application foundation, not a fully audited production SaaS. Authentication UI, password reset, full admin management screens, persistent planner/flashcard/attempt writes, server-verified payment checkout/webhooks, email notifications, rate limiting, audit logs, and comprehensive automated tests remain to be implemented before public launch.

The current question form writes to Supabase using the authenticated browser client. The database policy intentionally restricts question management to admins. The sample dashboard analytics are demo values; do not present them as real learner metrics.

## Subscriptions and payments
The membership page is a plan display only. It deliberately does not simulate successful payments or grant Premium from a browser action.

For Egypt, choose a payment provider and merchant account (for example Paymob or another locally supported provider). Implement this flow before taking payments:
1. A signed-in user selects a server-defined plan code; never accept the amount from the browser.
2. Your server creates a payment order with the provider using secret credentials stored only in server environment variables.
3. The provider redirects the user to its hosted checkout.
4. The provider sends a webhook/callback to your server.
5. Verify the callback signature/HMAC using the provider's official current documentation.
6. Check the transaction amount, currency, merchant/order reference and successful paid status with the provider.
7. Insert the provider event ID into `payment_events` (unique constraint prevents replay) and activate/update `subscriptions` server-side using the service-role key.
8. Handle refunds, chargebacks, failed payments, expiry, renewals and cancellations. Reconcile subscription state periodically.
9. On every premium API request, enforce entitlement on the server and in RLS. Never trust a client-side `isPremium` flag.

Do not deploy payment collection until the provider integration and webhook verification have been reviewed and tested in sandbox mode.

## Deployment
1. Push this project to a private GitHub repository.
2. Import it into Vercel.
3. Add the environment variables from `.env.example` in Vercel Project Settings.
4. Set `NEXT_PUBLIC_APP_URL` to the deployed HTTPS origin.
5. Deploy, then test authentication, RLS and premium access with separate student/admin accounts.

## Security checklist before launch
- Configure Supabase Auth redirect URLs and email confirmation.
- Keep the service-role key and payment secrets server-only.
- Add CAPTCHA/rate limiting to auth and write endpoints.
- Add admin audit logs and content moderation.
- Validate all inputs server-side (including option count and answer index).
- Add storage buckets with private access and signed URLs for protected material.
- Add backups, monitoring, error reporting and privacy/terms pages.
- Obtain permission for all lecture files, images and question content.
- Have qualified medical educators review educational content; this platform is not a diagnostic tool.
