# Mobile screens project prompt: Chapter invitations from Visitors

Implement the **mobile app only**. Preserve desktop/web visitor behavior. On the existing Visitors page, the top “Invite to my chapter” section has three invite buttons; give each button its own clearly labeled form and submit/share actions, while reusing existing project components, API client, validation, navigation, and design conventions.

## Before coding

- Inspect the mobile project structure and identify the Visitors screen, contact picker, join form, API layer, and platform share APIs.
- Keep the three existing invitation actions distinct. Do not combine them into one generic form.
- Limit these changes to phone layouts and native mobile behavior.

## Three invite forms

1. **Invite by email:** Select a chapter manually from all active chapters in a dropdown, enter recipient email (and name only if the app’s existing contact model supports it), then send. Use `POST /api/chapter-invites` with `{ chapterId, email, recipientName? }`. The backend sends the email containing the chapter invitation and a Join now link.
2. **Invite by SMS/text:** Select a chapter, enter a phone number, then open the phone’s SMS composer with a concise invitation and the chapter’s Join now link prefilled. Do not claim delivery or send SMS from the backend unless the mobile project already has an authorized SMS provider.
3. **Invite a saved contact:** Pick a person from the phone contact picker. If they have an email, show it prefilled and editable, then use the email invitation endpoint. If they have a phone number, allow SMS. Offer the device Share sheet for the available share targets as well.

Every form must load active chapter choices from the existing chapter API (`GET /api/chapters` or existing options endpoint), validate required fields, show loading/success/error states, and prevent duplicate taps while submitting. Do not hardcode chapter data.

## Phone share sheet

For the “Share” action, invoke the platform’s native share sheet (iOS/Android API already used by this project, or Web Share API if this is a mobile web screen). Share text should name the selected chapter and include the Join now URL. The share sheet should expose the phone’s available targets such as Messages/SMS, email, WhatsApp, and other installed apps; do not build a fake list of share apps. Handle cancellation gracefully.

## Join Now handoff

- Use the `joinUrl` returned from `POST /api/chapter-invites` for email and other shares.
- Links have the form `/join?chapterId=<id>&invite=<signed-token>`.
- On the Join now screen, read `chapterId` and `invite`, call `GET /api/chapter-invites/validate?chapterId=<id>&invite=<token>`, and prefill/show the validated chapter. The person still completes the regular join request fields.
- Submit the existing join form as usual, including `chapterId` in the request body. This creates a normal join request for the admin; keep existing admin review/acceptance behavior.
- If the invitation is invalid or expired, show a clear message and let the person continue with the standard join form, choosing no chapter or another chapter only if existing UI allows it. Never trust a chapter name supplied only in the URL.

## API contract available in backend

- `GET /api/chapters`: active chapters for the dropdown.
- `POST /api/chapter-invites` (authenticated): `{ "chapterId": 123, "email": "person@example.com", "recipientName": "Person" }`; returns `data.joinUrl`, `data.chapterName`, and email recipient details after sending the email.
- `GET /api/chapter-invites/validate?chapterId=123&invite=...` (public): returns validated chapter `{ id, chapterName, location }`; invite expires after 30 days.
- `POST /api/join-requests` (public): regular fields plus optional numeric `chapterId`; this routes into the existing admin join-request queue with the chapter attached.

## Acceptance criteria

- All three existing invite buttons open different, appropriate flows.
- Chapter selection works in the email and SMS forms, and saved-contact email is prefilled when available.
- Native share sheet is used for general sharing and contains the correct chapter-specific URL.
- Join Now validates invitation links, preselects the invited chapter, and submits that chapter with the join request.
- Existing desktop/web Visitor page and standard Join Now flow continue to work unchanged when no invitation parameters are present.
- Add or update mobile project tests only where that project’s normal workflow calls for them; report changed files and any platform limitations.
