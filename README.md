# Event RSVP & Simple Tickets (QR)

A complete Java Android app for event management with QR-based invitations, RSVP tracking, and ticket check-in.

## Features Implemented

### Core Functionality

- **Firebase Authentication**: Anonymous sign-in (extendable to email/Google login)
- **Event Management**: Create events with title, description, date/time, RSVP deadline, location, and capacity
- **QR Invitations**: Generate QR codes containing event details for easy sharing
- **RSVP System**: Scan invite QR to RSVP; generates unique ticket QR for each attendee
- **Ticket Display**: Shows unique QR ticket after RSVP for check-in
- **Host Check-In**: Scan attendee tickets to mark them as checked in
- **RSVP List**: View all RSVPs for an event (tap event to see invites, long-press to see RSVPs)
- **Share Functionality**: Share event invite QR codes via any app

### Technical Stack

- **Database**: Room (SQLite) for offline-first data persistence
- **QR Code**: ZXing library for generation and scanning
- **Scanner**: ZXing Android Embedded (CompoundBarcodeView)
- **UI**: Material Design components, RecyclerView for lists
- **Architecture**: Activities, Adapters, DAOs, offline-first with background threads

### Configuration

- minSdk: 21 (Android 5.0)
- targetSdk: 33
- Language: Java
- Package: com.example.eventrsvp

## Setup Instructions

### 1. Firebase Setup (Required for Auth)

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Create a new project or select existing
3. Add an Android app:
   - Package name: `com.example.eventrsvp`
   - Download `google-services.json`
4. Place `google-services.json` in `app/` folder
5. Add to bottom of `app/build.gradle`:
   ```gradle
   apply plugin: 'com.google.gms.google-services'
   ```
6. Sync Gradle

### 2. Build & Run

1. Open project in Android Studio
2. Let Gradle sync (may take a few minutes)
3. Connect device or start emulator
4. Click Run or press Shift+F10

## How to Use

### Host Flow (Create Event & Track RSVPs)

1. Launch app → Sign in anonymously
2. Tap **Create Event**
3. Fill in event details (use epoch millis for dates/deadline)
4. Tap **Create**
5. Tap **View My Events** → Select your event → Shows QR invite
6. Tap **Share** to send invite via WhatsApp/Email/etc
7. Long-press event in list to see **RSVP List**

### Guest Flow (RSVP & Get Ticket)

1. Launch app → Sign in anonymously
2. Tap **Scan Invite (RSVP)**
3. Scan the host's invite QR code
4. RSVP created → Ticket screen shows your unique QR ticket
5. Save/screenshot ticket for check-in

### Host Check-In Flow

1. Tap **Host Check-In Scanner** from main menu
2. Scan attendee ticket QR codes
3. App marks them as checked in (shows status)

## Project Structure

```
app/src/main/
├── java/com/example/eventrsvp/
│   ├── MainActivity.java              // Main menu
│   ├── LoginActivity.java             // Firebase anonymous auth
│   ├── CreateEventActivity.java       // Create new events
│   ├── EventListActivity.java         // List all events
│   ├── InviteActivity.java            // Show invite QR + share
│   ├── ScannerActivity.java           // Scan invite to RSVP
│   ├── TicketActivity.java            // Display ticket QR
│   ├── HostCheckInActivity.java       // Scan tickets to check in
│   ├── RSVPListActivity.java          // View RSVPs for event
│   ├── EventAdapter.java              // RecyclerView adapter
│   ├── RSVPAdapter.java               // RSVP list adapter
│   ├── data/
│   │   ├── Event.java                 // Event entity
│   │   ├── RSVP.java                  // RSVP entity
│   │   ├── EventDao.java              // Event queries
│   │   ├── RSVPDao.java               // RSVP queries
│   │   └── AppDatabase.java           // Room database
│   └── util/
│       ├── QRUtils.java               // QR generation
│       └── ShareUtils.java            // Share QR images
└── res/
    ├── layout/                        // All UI layouts
    └── values/                        // Strings, styles

```

## Known Limitations & TODOs

- Date/time input uses epoch millis (consider DatePicker/TimePicker UI)
- User ID is placeholder "local_user" until Firebase auth config added
- No input validation on CreateEvent form
- Share uses basic file URI (may need FileProvider on Android 10+)
- No unit tests yet (recommend adding for DAO and QR utils)
- Icons use default launcher icons (customize in `res/mipmap`)

## Next Steps / Enhancements

- Add DatePicker/TimePicker dialogs for event creation
- Implement email/Google sign-in (FirebaseUI)
- Add event editing and deletion
- Show formatted dates instead of epoch millis
- Add search/filter to event list
- Export RSVP list to CSV
- Push notifications for event reminders
- Cloud sync with Firestore (optional)
- Input validation and error handling
- Material theme customization

## Troubleshooting

**Build errors about Firebase?**

- Ensure `google-services.json` is in `app/` folder
- Add `apply plugin: 'com.google.gms.google-services'` to `app/build.gradle`

**Camera not working?**

- Grant camera permission when prompted
- Check `AndroidManifest.xml` has `<uses-permission android:name="android.permission.CAMERA" />`

**App crashes on login?**

- Firebase project must be set up and `google-services.json` added

## License

This project is a demonstration/educational app. Modify as needed.
