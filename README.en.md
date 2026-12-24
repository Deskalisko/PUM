<div align="center">

<p>
  <a href="README.md"><img src="https://img.shields.io/badge/Język-Polski-E5E7EB?style=for-the-badge" alt="Polski"></a>
  <a href="README.en.md"><img src="https://img.shields.io/badge/Language-English-16A34A?style=for-the-badge" alt="English"></a>
</p>

<h1>MotoLog</h1>

<p><strong>A mobile journal for refueling, fuel consumption, and vehicle maintenance costs on Android, with no account, no ads, and a core that works 100% offline.</strong></p>

<p>
  <a href="https://github.com/Deskalisko/PUM/releases/latest/download/app-release.apk"><img src="https://img.shields.io/badge/Download-APK%20(Android%2012%2B)-BDF56F?style=for-the-badge&logo=android&logoColor=17270B" alt="Download APK"></a>
  <a href="https://github.com/Deskalisko/PUM/releases/latest/download/motolog_demo_flota.csv"><img src="https://img.shields.io/badge/Sample%20data-Download%20CSV-F3F4F6?style=for-the-badge" alt="Sample CSV data"></a>
  <a href="README/prompt.txt" target="_blank"><img src="https://img.shields.io/badge/Prompts-prompt.txt-F3F4F6?style=for-the-badge" alt="Project prompts"></a>
  <a href="README/Zdjecia_diagramy/Dominik%20Kura%C5%9B.pdf" target="_blank"><img src="https://img.shields.io/badge/MD3%20Sketches-PDF-F3F4F6?style=for-the-badge" alt="MD3 Sketches PDF"></a>
  <a href="https://deskalisko.github.io/PUM/privacy-policy.html" target="_blank"><img src="https://img.shields.io/badge/Privacy-Policy-F3F4F6?style=for-the-badge" alt="Privacy policy"></a>
</p>

</div>

---

## Table of Contents

1. [Problem analysis and review of existing solutions](#1-problem-analysis-and-review-of-existing-solutions)
2. [Business description of the system](#2-business-description-of-the-system)
3. [System and environment modeling](#3-system-and-environment-modeling)
4. [Technical description of the system](#4-technical-description-of-the-system)
5. [Data structure and models](#5-data-structure-and-models)
6. [User interface (GUI) design — conceptual stage](#6-user-interface-gui-design--conceptual-stage)
7. [Implementation of key mechanisms](#7-implementation-of-key-mechanisms)
8. [Application user interface showcase](#8-application-user-interface-showcase)
9. [Testing and project setup guide](#9-testing-and-project-setup-guide)
10. [Summary](#10-summary)
11. [Project prompts and privacy](#11-project-prompts-and-privacy)

---

## 1. Problem analysis and review of existing solutions

Vehicle ownership costs include regular refueling or charging, as well as servicing, insurance, technical inspections, and lease payments. Many drivers keep track of these expenses on paper receipts, in scattered notes, or simply try to remember them. That fragmentation makes it hard to calculate real running costs and spot a sudden spike in fuel consumption, which often signals a mechanical issue. The problem grows when a household owns several vehicles, making it easy to forget an expiring third-party liability (OC) policy or technical inspection.

### 1.1. Rationale for developing the solution

Vehicle expense tracking apps on the market do not always work well in daily use. Many require an account and constant internet access, which gets in the way of logging data quickly at a gas station with weak signal or in an underground garage. Some free tools lock detailed statistics, receipt scanning, or backups behind a paid subscription or clutter the screen with ads.

**MotoLog** solves these problems by keeping data storage and processing directly on the user's phone. As a result, the system is fast, requires no registration, works regardless of network connectivity, and provides free file export for moving history between devices.

#### Main system goals

The main goal is to simplify logging refueling and charging through receipt reading (OCR) and automatic calculation of average fuel or energy consumption and vehicle range. The app also organizes expenses into categories, stores entry history, and forecasts the monthly budget. The system supports multiple vehicles with different powertrains (including dual-fuel and hybrid cars), lets users export and import data via file, and sends local notifications about upcoming payments and inspections.

A detailed analysis of business problems, project scope, and the full list of system requirements and rules is described in section [2. Business description of the system](#2-business-description-of-the-system).

### 1.2. Review of existing solutions

Four existing tools that help drivers track fuel consumption and operating costs were analyzed: the browser calculator **[spalanie.formuly.pl](https://spalanie.formuly.pl)**, the mobile apps **Drivvo** and **Yanosik**, and the web/mobile platform **Spritmonitor**.

#### Solution 1: spalanie.formuly.pl

**[spalanie.formuly.pl](https://spalanie.formuly.pl)** is a free online calculator available only in a web browser, with no mobile apps or account registration. It provides two simple stateless forms: an average fuel consumption calculator (including cost per 100 km) and a planned trip cost calculator, alongside formulas and tips.

- **Pros:** instant use with no login, clear real-time calculation results, no personal data submitted.
- **Limitations:** no history saving or vehicle profiles, no non-fuel expense tracking, charts, or reminders, requires constant internet access.

<div align="center">
<table>
  <tr>
    <th align="center">Average fuel consumption calculator</th>
    <th align="center">Trip cost calculator</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/formula_5.png" alt="Average fuel consumption calculator" width="380"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/formula_4.png" alt="Trip cost calculator" width="380"></td>
  </tr>
</table>
<p><em>Calculator views on spalanie.formuly.pl: consumption per 100 km and trip cost (own compilation based on screenshots from the website).</em></p>
</div>

#### Solution 2: Drivvo

**Drivvo** is a full-featured vehicle logbook for Android, iOS, and the web. It requires creating a user account and syncs data in the cloud. It lets drivers record refueling with fuel consumption, manage multiple vehicles, categorize expenses, and set time- and mileage-based reminders.

- **Pros:** broad catalog of expense categories and reminder templates, event timeline, clear cost summaries, and multi-vehicle support.
- **Limitations:** requires account registration, hides part of the home screen statistics, and requires a paid PRO subscription to remove ads, create backups, and export data (CSV/Excel).

<div align="center">
<table>
  <tr>
    <th align="center">Home screen</th>
    <th align="center">Quick entry adding</th>
    <th align="center">Reminder templates</th>
    <th align="center">Paid PRO plan scope</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/drivvo_8.jpg" alt="Drivvo home screen" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/drivvo_9.jpg" alt="Drivvo quick add" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/drivvo_10.jpg" alt="Drivvo reminders" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/drivvo_12.jpg" alt="Drivvo PRO" width="200"></td>
  </tr>
</table>
<p><em>Key views of the Drivvo app: timeline with locked summary, event picker, reminders, and paid features (own compilation based on screenshots from Drivvo).</em></p>
</div>

#### Solution 3: Yanosik

**Yanosik** is a Polish mobile app (Android, iOS) combining navigation and road alerts with a Garage module. After creating an account, users can add vehicles by license plate number, store document templates, set reminders for OC insurance and technical inspections, and record expenses in basic categories.

- **Pros:** free access to the vehicle module, quick date buttons (Today, Yesterday), clear cost breakdown by category, and document templates in the Folder.
- **Limitations:** no odometer field in the fuel form and no fuel consumption calculation, redirects to the external PanParagon app for receipt scanning, full-screen ads, and requires an account and constant internet access.

<div align="center">
<table>
  <tr>
    <th align="center">Garage and services screen</th>
    <th align="center">Refueling form</th>
    <th align="center">Expense chart and OCR</th>
    <th align="center">Cost summary</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/yanosik_6.jpg" alt="Yanosik Garage" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/yanosik_13.jpg" alt="Yanosik refueling" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/yanosik_14.jpg" alt="Yanosik OCR" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/yanosik_16.jpg" alt="Yanosik costs" width="200"></td>
  </tr>
</table>
<p><em>Selected views of the Yanosik app: garage, fuel entry, PanParagon banner, and expense summary (own compilation based on screenshots from Yanosik).</em></p>
</div>

#### Solution 4: Spritmonitor

**Spritmonitor** is a European platform (web portal plus Android and iOS apps) for detailed tracking of fuel consumption, electricity use, and operating costs. It can be used locally without an account or synced with the portal, distinguishes full and partial refuelings, supports multiple vehicles, and offers free data export to CSV files.

- **Pros:** works without mandatory registration, high accuracy of consumption calculations (including kWh/100 km), free CSV export, date- and mileage-based reminders, and comparison against a database of vehicle models.
- **Limitations:** outdated, form-heavy interface, default currency bugs (EUR or ARS despite Polish language settings), entries made public by default when creating an account, and ads in the free version.

<div align="center">
<table>
  <tr>
    <th align="center">Login screen</th>
    <th align="center">Refueling form</th>
    <th align="center">Reminders</th>
    <th align="center">Free data export</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/Spritmonitor_1.jpg" alt="Spritmonitor start" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/Spritmonitor_7.jpg" alt="Spritmonitor refueling" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/Spritmonitor_18.jpg" alt="Spritmonitor reminders" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/inne_rozw/Spritmonitor_33.jpg" alt="Spritmonitor CSV" width="200"></td>
  </tr>
</table>
<p><em>Key views of Spritmonitor: start without an account, entry form, service alerts, and CSV export (own compilation based on screenshots from Spritmonitor).</em></p>
</div>

#### Comparison of analyzed systems

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Criterion</th>
      <th align="center"><a href="https://spalanie.formuly.pl">spalanie.formuly.pl</a></th>
      <th align="center">Drivvo</th>
      <th align="center">Yanosik</th>
      <th align="center">Spritmonitor</th>
      <th align="center"><strong>MotoLog</strong></th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Platforms</strong></td>
      <td>Web browser</td>
      <td>Android, iOS, Web</td>
      <td>Android, iOS</td>
      <td>Android, iOS, Web</td>
      <td><strong>Android 12+</strong><br>(smartphones and tablets)</td>
    </tr>
    <tr>
      <td><strong>Main features</strong></td>
      <td>Fuel consumption and trip cost calculator, formulas</td>
      <td>Refueling, cost, service, trip, and income journal, charts</td>
      <td>Navigation, road alerts, expense log, document Folder</td>
      <td>Fuel (L and kWh) and cost tracking, model database comparison</td>
      <td>Refueling (L and kWh) and expense journal, <strong>two-phase range calculator</strong>, trip planner, budget forecast</td>
    </tr>
    <tr>
      <td><strong>Account and offline mode</strong></td>
      <td>No account, requires internet</td>
      <td>Account and vendor cloud</td>
      <td>Account for vehicle services, requires internet</td>
      <td>Optional account, local mode available</td>
      <td>No account, <strong>local offline database</strong><br>(optional online bug reports)</td>
    </tr>
    <tr>
      <td><strong>Multiple vehicles</strong></td>
      <td>No vehicle saving</td>
      <td>Yes (limited in free version)</td>
      <td>Yes (in driver account)</td>
      <td>Yes (separate profiles and stats)</td>
      <td>Yes (unlimited profiles, 1:1 photos, 1–2 power sources)</td>
    </tr>
    <tr>
      <td><strong>OCR scanning</strong></td>
      <td>None</td>
      <td>Paid plan only</td>
      <td>None (redirects to PanParagon)</td>
      <td>Photo attachments only</td>
      <td><strong>Built-in offline (ML Kit v2)</strong>,<br>multi-fuel support and field correction</td>
    </tr>
    <tr>
      <td><strong>Reminders</strong></td>
      <td>None</td>
      <td>By date and mileage</td>
      <td>OC insurance and technical inspection</td>
      <td>By date and mileage</td>
      <td><strong>Hybrid:</strong> date with time, recurrence, and mileage threshold (&lt;= 1,000 km)</td>
    </tr>
    <tr>
      <td><strong>Interface (UX)</strong></td>
      <td>Simple web form</td>
      <td>Modern, but cluttered screen</td>
      <td>Complex assistant with banners</td>
      <td>Outdated, technical form layout</td>
      <td><strong>Native Material Design 3</strong> (light / dark / system), PL/EN, accessibility mode, tablet layout</td>
    </tr>
    <tr>
      <td><strong>Pricing model</strong></td>
      <td>Free</td>
      <td>Freemium (PRO unlocks stats and export)</td>
      <td>Free with ads</td>
      <td>Free with ads (paid ad removal)</td>
      <td><strong>Free</strong>, no ads or subscriptions</td>
    </tr>
    <tr>
      <td><strong>Export and backup</strong></td>
      <td>None</td>
      <td>CSV/Excel export and backup in PRO plan</td>
      <td>None</td>
      <td>Free CSV export</td>
      <td><strong>Free export and atomic CSV import</strong> (41 columns)</td>
    </tr>
  </tbody>
</table>
</div>

### 1.3. Key differentiators of MotoLog

Compared to the analyzed solutions, MotoLog stands out with the following features:

- **Privacy and free data export.** Vehicle history is stored locally on the device, with no account or login. Data can be exported and restored in a lossless CSV file (41 columns), and wiped completely if needed after biometric or phone PIN confirmation.
- **Modern Material Design 3 interface.** The app supports light, dark, and system themes, Polish and English languages, UI scaling (88%, 100%, 115%), and accessibility mode. On tablets, it automatically switches to a navigation rail and a two-column Master–Detail layout.
- **Built-in local OCR module.** Reading quantity, price, cost, and fuel type from a receipt works offline on the device. For dual-fuel vehicles, the user selects the right source from the detected list, and every field can be edited before saving.
- **Automatic entry consistency validation.** The form calculates the third value live from any two entered (`quantity`, `price`, `cost`), enforces odometer chronology, and warns about backdated entries.
- **Multi-powertrain support and hybrid reminders.** One journal covers combustion, LPG, PHEV hybrid, and electric vehicles (L/100 km and kWh/100 km), a two-phase range calculator, a trip planner, and a budget forecast. Notifications work by date with an exact time (and custom recurrence) or by mileage (`<= 1,000 km` until the next service).

---

## 2. Business description of the system

The system is a mobile application for drivers and owners of one or more vehicles: combustion, hybrid, and electric. Users log events right at the gas station, at the charger, or after a workshop visit.

### 2.1. Current state description

Currently, drivers usually track vehicle expenses manually in a fragmented way:

1. The driver refuels the vehicle or pays operating costs (insurance, service, lease payment).
2. Expense and odometer details are kept in memory or jotted down in loose notes and on receipts.
3. Calculating average fuel consumption requires manual calculator math using the recorded mileage and fuel amount.
4. The driver tracks technical inspection dates, OC/AC insurance policies, and lease payments manually without automatic reminders.
5. With several vehicles, there is no single place to compare their maintenance costs.

As a result, it is easy to lose track of car spending, hard to get accurate fuel consumption figures, and important inspections or OC insurance renewals are often remembered at the last minute.

### 2.2. Identification of business problems

Based on the current state analysis, the following key business problems were identified:

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="left">Identified problem</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>P-01</strong></td>
      <td>No way to quickly calculate real fuel/energy consumption right after refueling.</td>
    </tr>
    <tr>
      <td align="center"><strong>P-02</strong></td>
      <td>Difficulty estimating monthly vehicle ownership costs due to scattered expense data.</td>
    </tr>
    <tr>
      <td align="center"><strong>P-03</strong></td>
      <td>Risk of missing important payment deadlines, OC/AC insurance renewals, and periodic technical inspections.</td>
    </tr>
    <tr>
      <td align="center"><strong>P-04</strong></td>
      <td>No convenient way to manage operating data for more than one vehicle in a single place.</td>
    </tr>
    <tr>
      <td align="center"><strong>P-05</strong></td>
      <td>Inability to record data when there is no internet connection on the road.</td>
    </tr>
  </tbody>
</table>
</div>

### 2.3. Target state description

After adopting the app, keeping a vehicle log works as follows:

1. The user opens the app on their smartphone right after refueling or incurring an operating expense.
2. The system saves the entry to the on-device database and works fully without internet access.
3. The app automatically calculates average consumption (L/100 km or kWh/100 km) and estimates available vehicle range.
4. The system generates clear expense statistics and forecasts next month's budget from historical data.
5. The app sends a notification reminding about an upcoming technical inspection, insurance payment, or next service mileage threshold.
6. The user switches easily between their vehicle profiles inside one app.
7. At any time, the user performs a free export and restore of vehicle history via CSV to back up data or move it to another device.

### 2.4. Identification of stakeholders

The following stakeholder groups and roles were identified for the system:

- **User**: the person directly using the app. Enters refueling and cost data, analyzes fuel/energy consumption statistics, and receives reminders about payment and inspection dates.
- **Author / System developer**: responsible for building and maintaining the app. Focused on stability, fixing bugs based on user feedback, and adding new features.
- **Co-owners and household members (indirect stakeholders)**: people who do not use the app directly, but care about tracking shared vehicle expenses and keeping insurance and inspections on schedule.

### 2.5. System scope definition

#### Features in scope

- creating, editing, and deleting vehicle profiles (make, model, license plate number, model year, odometer, photo from device storage with 1:1 cropping, up to two independent power sources with tank or battery capacity),
- recording refuelings (odometer reading, fuel or energy amount, total cost, option to mark a missed refueling) in one shared history list with separate average consumption calculation for each power source,
- optical character recognition (OCR) from receipt photos (including multiple fuel lines on one receipt) with review and manual correction of extracted fields,
- two-phase vehicle range calculator based on fuel/energy level and calculated average consumption (PHEV, LPG+petrol, single source),
- recording additional expenses split by category (repairs, OC/AC insurance, lease payments with recurrence, technical inspections, other),
- scheduling and automatically generating local system notifications for upcoming payments, inspections, and next service mileage (`<= 1,000 km`, including recurring obligations),
- generating a spending forecast for next month based on aggregated historical data,
- offline-first core operation with local on-device storage, plus an optional _Report a problem_ form that sends reports with screenshots via Cloudflare Worker,
- switching views between defined vehicles, Material Design 3 theme modes (System / Light / Dark), adaptive tablet layout, PL/EN language, UI scaling, and Accessibility mode,
- 12-step interactive onboarding walkthrough and an empty garage screen for new users,
- exporting and restoring vehicle entry history via CSV file (41 columns) and clearing the entire database after biometric or device lock confirmation.

#### Features out of scope

- **Direct communication with vehicle hardware:** The system does not read live car parameters through diagnostic interfaces (such as OBD-II or Bluetooth adapters).
- **Automatic fetching of external data:** The app does not pull fuel prices or exchange rates from external web services.
- **Advanced geolocation services:** The app does not include satellite navigation with route calculation and turn-by-turn guidance.
- **Cloud sync and iOS support:** The app does not synchronize its database on external servers and does not have an iOS version.

### 2.6. System requirements

#### Functional requirements

The functional requirements specification defines the system features derived from process and business problem analysis (`WF-01`–`WF-17`).

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="left">Functional requirement</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>WF-01</strong></td>
      <td>The system must let the user add and edit a vehicle profile with make (min. 2 characters), model, unique license plate number (min. 3 characters), model year (<code>1900</code>–current year + 1), initial odometer reading, one or two distinct power sources (Petrol, Diesel, LPG, Electric, keeping backward compatibility with 95/98 in the database), capacity of each tank or battery (<code>1–300</code> L/kWh), and a photo from device storage with 1:1 cropping.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-02</strong></td>
      <td>The system must let the user log a refueling or charging entry with date, power source selection, odometer reading, fuel/energy amount, unit price (per liter or kWh), total cost, and an option to mark a missed previous refueling, automatically calculating the third value from the two entered.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-03</strong></td>
      <td>The system must automatically calculate average fuel or energy consumption per 100 km between full refuelings, separately for each defined power source in the vehicle, excluding entries marked as preceded by a missed refueling.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-04</strong></td>
      <td>The system must let the user calculate estimated vehicle range (two-phase for PHEV and LPG+petrol, using Last / Last 3 / All windows) as well as required fuel/energy or budget-based range for a planned trip.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-05</strong></td>
      <td>The system must let the user record operating expenses grouped by category (repair, insurance, lease, inspection, other) with custom recurrence (weeks / months / years and optional end date).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-06</strong></td>
      <td>The system must let the user schedule, edit, and generate local notifications for payment deadlines, inspections, and next service mileage thresholds (<code>&lt;= 1,000 km</code> threshold calculated for the latest entry in each service category; the Home screen also shows a <code>30-day</code> window), including automatic creation of a default reminder (7 days before the due date at 09:00, with customizable days, hour, and minutes in Settings) and multiple custom reminders per event.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-07</strong></td>
      <td>The system must generate a spending forecast for the upcoming month based on average fuel costs from a selected range (excluding the incomplete current month when earlier months are available) and scheduled/recurring operating obligations.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-08</strong></td>
      <td>The system must let the user switch the active view between multiple defined vehicles.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-09</strong></td>
      <td>The system must let the user browse, filter, edit, and delete the history of all entries for the selected vehicle (deletion is available from the edit screen after confirmation).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-10</strong></td>
      <td>The system must perform all data read and write operations in a local on-device database without requiring an internet connection.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-11</strong></td>
      <td>The system must let the user scan a receipt with the device camera and automatically extract refueling data (OCR, including detection of multiple fuels with user selection), with the ability to retake the photo and manually edit any field before saving.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-12</strong></td>
      <td>The system must let the user export entry history to a CSV file (for selected vehicles or the whole database, 41 columns) and atomically restore data from a CSV file (merge with preview).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-13</strong></td>
      <td>The system must guide a new user through an empty garage screen and a 12-step interactive walkthrough (<em>spotlight</em>) highlighting the main app features, with the option to replay it from the More tab.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-14</strong></td>
      <td>The system must let the user personalize the interface in Settings: language (PL/EN), Material Design 3 theme (System / Light / Dark), UI scale (88%, 100%, 115%), and Accessibility mode.</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-15</strong></td>
      <td>The system must automatically adapt screen layouts to smartphones (minimum width <code>320 dp</code>) and tablets (navigation rail and two-column Master–Detail view).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-16</strong></td>
      <td>The system must let the user wipe all data from the local database after confirmation in a dialog and, if biometrics or screen lock is configured on the device, additional authentication (<code>BiometricPrompt</code>).</td>
    </tr>
    <tr>
      <td align="center"><strong>WF-17</strong></td>
      <td>The system must provide an optional manual bug report form with support for attaching up to 2 screenshots and sending via Cloudflare Worker.</td>
    </tr>
  </tbody>
</table>
</div>

#### Mapping functional requirements to business problems

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Business problem</th>
      <th align="left">Related functional requirements</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>P-01</strong> — No ongoing fuel consumption calculation</td>
      <td>WF-02, WF-03, WF-04, WF-11</td>
    </tr>
    <tr>
      <td><strong>P-02</strong> — Difficulty estimating costs</td>
      <td>WF-05, WF-07, WF-09, WF-12</td>
    </tr>
    <tr>
      <td><strong>P-03</strong> — Risk of missing deadlines</td>
      <td>WF-06</td>
    </tr>
    <tr>
      <td><strong>P-04</strong> — No multi-vehicle support</td>
      <td>WF-01, WF-08, WF-12, WF-15</td>
    </tr>
    <tr>
      <td><strong>P-05</strong> — Inability to record data offline</td>
      <td>WF-10</td>
    </tr>
  </tbody>
</table>
</div>

_Cross-cutting requirements `WF-13`, `WF-14`, `WF-16`, and `WF-17` support user onboarding, ergonomics, local data security, and app maintenance, and do not introduce separate business problems beyond `P-01`–`P-05`._

#### Non-functional requirements

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="center">Category</th>
      <th align="left">Non-functional requirement</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>WNF-01</strong></td>
      <td align="center">Performance</td>
      <td>With a local database of 1,000 entries, calculating fuel consumption and refreshing the chart must take under 0.8 s, while local receipt photo processing by the OCR module and exporting data to a CSV file must take under 3 s.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-02</strong></td>
      <td align="center">Usability</td>
      <td>The interface must follow Material Design 3 (System / Light / Dark themes, responsive layout for phones and tablets, Accessibility mode, PL/EN languages). The refueling form allows quick entry saving once the odometer, quantity, and cost are filled in.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-03</strong></td>
      <td align="center">Reliability</td>
      <td>The core system handles all saving, reading, and analytics 100% locally on the device without an internet connection, with atomic CSV import inside a database transaction.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-04</strong></td>
      <td align="center">Compatibility</td>
      <td>The app runs on Android 12.0 (API 31) and newer on screens with a minimum width of <code>320 dp</code> (<code>requiresSmallestWidthDp="320"</code>), requires free device storage for the database, photos, and CSV files, and requires at least an 8 Mpx camera with autofocus for the OCR module.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-05</strong></td>
      <td align="center">Availability</td>
      <td>All app features (including the OCR module, full statistics, and CSV export) are available without creating an account, displaying ads, or paying subscription fees.</td>
    </tr>
    <tr>
      <td align="center"><strong>WNF-06</strong></td>
      <td align="center">Security and privacy</td>
      <td>Automatic Android backup is disabled (<code>allowBackup="false"</code>), the app uses a minimal set of permissions (<code>INTERNET</code>, <code>POST_NOTIFICATIONS</code>, <code>RECEIVE_BOOT_COMPLETED</code>, and <code>USE_BIOMETRIC</code> from the <code>androidx.biometric</code> library), and deleting the entire database requires confirmation plus biometric or device-lock authentication (if configured).</td>
    </tr>
  </tbody>
</table>
</div>

### 2.7. Business rules

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="left">Business rule</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>RB-01</strong></td>
      <td>The odometer reading in a new refueling entry for a given vehicle must be greater than the reading in the previous entry, and when editing an entry in the middle of history, it must also remain lower than the reading in the next entry.</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-02</strong></td>
      <td>Average consumption is calculated exclusively between refuelings marked as full, separately for each fuel/energy source defined for the vehicle, unless the entry is marked as preceded by a missed refueling.</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-03</strong></td>
      <td>For every defined operating expense deadline (e.g., insurance policy, technical inspection, service, or lease installment), the system generates an automatic reminder before the event date by default (7 days prior at 09:00, configurable in Settings), allowing the user to adjust the date with hour and minutes, add additional notifications, and use odometer alerts (<code>&lt;= 1 000 km</code> for the latest entry in a given service category).</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-04</strong></td>
      <td>Total cost, fuel (l) or energy (kWh) quantity, and unit price must be positive and arithmetically consistent (<code>cost = quantity × unit price</code> with a rounding tolerance of 0.01). Entering any two of these values automatically calculates the third, and a larger discrepancy blocks saving and shows an error message.</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-05</strong></td>
      <td>The date of a new refueling entry should not be earlier than the date of the last recorded entry for that vehicle. Attempting to record an entry with an earlier date shows a non-blocking warning in the form stating the date of the last entry, allowing the user to change it or save a backdated entry.</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-06</strong></td>
      <td>The vehicle registration plate number must be unique in the local database (<code>UNIQUE</code> index on the <code>plate</code> column of the <code>vehicle</code> table).</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-07</strong></td>
      <td>Each vehicle must have from 1 to 2 distinct fuel/energy source types, and the capacity of each tank or battery must be within <code>1–300</code> (l or kWh).</td>
    </tr>
  </tbody>
</table>
</div>

#### Mapping of business rules to functional requirements

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Business rule</th>
      <th align="center">Related functional requirement</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><strong>RB-01</strong></td>
      <td align="center">WF-02, WF-09</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-02</strong></td>
      <td align="center">WF-03</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-03</strong></td>
      <td align="center">WF-06</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-04</strong></td>
      <td align="center">WF-02</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-05</strong></td>
      <td align="center">WF-02</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-06</strong></td>
      <td align="center">WF-01</td>
    </tr>
    <tr>
      <td align="center"><strong>RB-07</strong></td>
      <td align="center">WF-01, WF-02, WF-03</td>
    </tr>
  </tbody>
</table>
</div>

---

## 3. System and environment modeling

> The UML diagrams in this chapter and the schemas in Chapter 5 reflect the application at the end of the university project. Later changes made during personal development (new History filters, all-vehicles mode in the selector, clickable month details in Analytics, and periodic permission checks) are documented separately in section [10.3. Post-project evolution](#103-post-project-evolution) without redrawing the original diagrams.

This chapter presents the application design in UML notation based on the requirements from section [2. Business description of the system](#2-business-description-of-the-system). It includes a use case diagram with scenarios for the main operations, activity diagrams for registering refuelings and expenses, sequence diagrams showing message exchange, and state machine diagrams for selected objects.

### 3.1. Use case diagram

Two actors interact with the app:

- **User** — a driver or vehicle owner who records refuelings and expenses, views fuel and energy consumption statistics, manages vehicles, configures settings, and sets reminders.
- **Android System** — the phone environment responsible for running background tasks (`AlarmManager`, `BroadcastReceiver`), restoring alarms after restart (`BOOT_COMPLETED`), and displaying local notifications.

#### List of use cases

The identified system use cases (`UC01`–`UC22`) follow from the analysis of actor goals and functional scope.

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Identifier</th>
      <th align="left">Use case name</th>
      <th align="center">Actor</th>
    </tr>
  </thead>
  <tbody>
    <tr><td align="center"><strong>UC01</strong></td><td>Add vehicle profile</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC02</strong></td><td>Edit vehicle profile</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC03</strong></td><td>Delete vehicle profile</td><td align="center">Extends UC02</td></tr>
    <tr><td align="center"><strong>UC04</strong></td><td>Switch active vehicle</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC05</strong></td><td>Register refueling</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC06</strong></td><td>Verify refueling data consistency</td><td align="center">Used by UC05</td></tr>
    <tr><td align="center"><strong>UC07</strong></td><td>Calculate average consumption</td><td align="center">Extends UC05</td></tr>
    <tr><td align="center"><strong>UC08</strong></td><td>Scan receipt (OCR)</td><td align="center">Extends UC05</td></tr>
    <tr><td align="center"><strong>UC09</strong></td><td>Calculate range and trip requirements</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC10</strong></td><td>Register operating expense</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC11</strong></td><td>Configure reminders</td><td align="center">Extends UC10, UC15</td></tr>
    <tr><td align="center"><strong>UC12</strong></td><td>Trigger local notification</td><td align="center">Android System</td></tr>
    <tr><td align="center"><strong>UC13</strong></td><td>View analytics and budget forecast</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC14</strong></td><td>Browse entry history</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC15</strong></td><td>Edit history entry</td><td align="center">Extends UC14</td></tr>
    <tr><td align="center"><strong>UC16</strong></td><td>Delete history entry</td><td align="center">Extends UC15</td></tr>
    <tr><td align="center"><strong>UC17</strong></td><td>Export history to CSV</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC18</strong></td><td>Import history from CSV</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC19</strong></td><td>Complete onboarding tutorial</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC20</strong></td><td>Personalize interface and accessibility</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC21</strong></td><td>Clear all app data</td><td align="center">User</td></tr>
    <tr><td align="center"><strong>UC22</strong></td><td>Report an app bug</td><td align="center">User</td></tr>
  </tbody>
</table>
</div>

#### Diagram and relationship description

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/UseCaseDiagram1_en.png" alt="Use case diagram" width="880"></p>

<p align="center"><em>Use case diagram (created by the author using Software Ideas Modeler).</em></p>

Two types of dependencies are used on the diagram:

- **«include» relationship:** links registering a refueling (`UC05`) with verifying data consistency (`UC06`), because odometer and amount checks run on every save. The arrow points from the base use case to the included one.
- **«extend» relationships:** cover optional or conditional features (the arrow points from the extending use case to the base one):
  - calculating average consumption (`UC07`) and scanning a receipt (`UC08`) extend adding a refueling (`UC05`),
  - configuring reminders (`UC11`) extends adding an expense (`UC10`) and editing an entry (`UC15`),
  - deleting a vehicle profile (`UC03`) stems from editing it (`UC02`), and deleting a single entry (`UC16`) stems from editing a history item (`UC15`).

The remaining lines are associations showing the participation of the User and the Android System in individual actions.

#### Mapping of functional requirements to the diagram

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">ID</th>
      <th align="left">Functional requirement</th>
      <th align="center">Actor</th>
      <th align="center">Use case</th>
    </tr>
  </thead>
  <tbody>
    <tr><td align="center"><strong>WF-01</strong></td><td>Adding, editing, and deleting vehicle profiles (including 1:1 photo cropping).</td><td align="center">User</td><td align="center">UC01, UC02, UC03</td></tr>
    <tr><td align="center"><strong>WF-02</strong></td><td>Registering and validating refueling data consistency.</td><td align="center">User</td><td align="center">UC05, UC06</td></tr>
    <tr><td align="center"><strong>WF-03</strong></td><td>Calculating average consumption.</td><td align="center">------</td><td align="center">UC07</td></tr>
    <tr><td align="center"><strong>WF-04</strong></td><td>Calculating vehicle range and planned trip requirements.</td><td align="center">User</td><td align="center">UC09</td></tr>
    <tr><td align="center"><strong>WF-05</strong></td><td>Registering operating expenses with categories and recurrence.</td><td align="center">User</td><td align="center">UC10</td></tr>
    <tr><td align="center"><strong>WF-06</strong></td><td>Scheduling hybrid reminders and triggering background notifications.</td><td align="center">User / Android System</td><td align="center">UC11, UC12</td></tr>
    <tr><td align="center"><strong>WF-07</strong></td><td>Viewing monthly expense forecast.</td><td align="center">User</td><td align="center">UC13</td></tr>
    <tr><td align="center"><strong>WF-08</strong></td><td>Switching the active view between vehicles.</td><td align="center">User</td><td align="center">UC04</td></tr>
    <tr><td align="center"><strong>WF-09</strong></td><td>Browsing, filtering, editing, and deleting operating history entries.</td><td align="center">User</td><td align="center">UC14, UC15, UC16</td></tr>
    <tr><td align="center"><strong>WF-10</strong></td><td>Saving and reading data in a local offline database.</td><td align="center">------</td><td align="center">UC01–UC03, UC05, UC10, UC14–UC18, UC21</td></tr>
    <tr><td align="center"><strong>WF-11</strong></td><td>Scanning a receipt and reading data via the OCR module (including multiple fuels).</td><td align="center">User</td><td align="center">UC08</td></tr>
    <tr><td align="center"><strong>WF-12</strong></td><td>Exporting and atomically importing history from a CSV file (41 columns).</td><td align="center">User</td><td align="center">UC17, UC18</td></tr>
    <tr><td align="center"><strong>WF-13</strong></td><td>Empty garage screen and 12-step onboarding tutorial.</td><td align="center">User</td><td align="center">UC19</td></tr>
    <tr><td align="center"><strong>WF-14</strong></td><td>Personalizing language (PL/EN), MD3 theme, UI scale, and Accessibility mode.</td><td align="center">User</td><td align="center">UC20</td></tr>
    <tr><td align="center"><strong>WF-15</strong></td><td>Adaptive screen layout for phones and tablets (<code>&gt;= 320 dp</code>).</td><td align="center">------</td><td align="center">Cross-cutting GUI property (UC01–UC22)</td></tr>
    <tr><td align="center"><strong>WF-16</strong></td><td>Clearing the entire database with confirmation and optional biometrics.</td><td align="center">User</td><td align="center">UC21</td></tr>
    <tr><td align="center"><strong>WF-17</strong></td><td>Optional manual bug reporting (up to 2 screenshots).</td><td align="center">User</td><td align="center">UC22</td></tr>
  </tbody>
</table>
</div>

#### Detailed use case specifications

##### Use case UC05: Register refueling

This scenario describes adding a new refueling or charging entry along with data validation, average consumption calculation on a full tank, and checking service odometer thresholds.

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Element</th>
      <th align="left">Description</th>
    </tr>
  </thead>
  <tbody>
    <tr><td><strong>Identifier</strong></td><td>UC05</td></tr>
    <tr><td><strong>Name</strong></td><td>Register refueling</td></tr>
    <tr><td><strong>Primary actor</strong></td><td>User</td></tr>
    <tr><td><strong>Goal</strong></td><td>Enter data for a new refueling or charging event, verify field validity, optionally calculate average fuel/energy consumption, and check service odometer alerts.</td></tr>
    <tr><td><strong>Preconditions</strong></td><td>The app is running and at least one active vehicle profile exists in the system.</td></tr>
    <tr><td><strong>Relationships</strong></td><td>«include» UC06 — Verify refueling data consistency; «extend» UC07 — Calculate average consumption; «extend» UC08 — Scan receipt (OCR)</td></tr>
    <tr><td><strong>Postconditions — success</strong></td><td>The new refueling entry is saved in the database, the vehicle's current odometer reading is derived from the new maximum across entries, service odometer alerts (<code>&lt;= 1 000 km</code>) are checked, and for a full-tank refueling (with uninterrupted entry continuity) average consumption is calculated for the selected fuel/energy source.</td></tr>
    <tr><td><strong>Postconditions — failure</strong></td><td>The entry is not saved. The system displays a validation error message and keeps the form open for correction.</td></tr>
  </tbody>
</table>
</div>

**Main flow UC05:**

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Step</th>
      <th align="left">Actor action</th>
      <th align="left">System response</th>
    </tr>
  </thead>
  <tbody>
    <tr><td align="center"><strong>1</strong></td><td>Selects the option to add a new refueling.</td><td>Displays the form with the current date, an empty odometer field, and the vehicle's first fuel/energy source selected by default.</td></tr>
    <tr><td align="center"><strong>2</strong></td><td>Confirms or changes the fuel/energy source and enters the odometer reading, fuel/energy quantity, and total cost (manually or by scanning a receipt with OCR — UC08).</td><td>Calculates the third value in real time from any two entered values (RB-04) and updates the estimated consumption preview.</td></tr>
    <tr><td align="center"><strong>3</strong></td><td>Submits the form using the save button.</td><td>Validates the fields (<code>odometer &gt;= 0</code>, positive quantity, price, and cost) and calculates average consumption for a full tank (UC07, RB-02).</td></tr>
    <tr><td align="center"><strong>4</strong></td><td>---</td><td>Saves the entry in the local database (WF-10) and runs the service threshold check (<code>checkOdometerReminders</code>, <code>&lt;= 1 000 km</code>).</td></tr>
    <tr><td align="center"><strong>5</strong></td><td>---</td><td>Displays a save confirmation, shows the calculated consumption, and refreshes the home screen.</td></tr>
  </tbody>
</table>
</div>

**Alternative and exception flows UC05:**

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Step</th>
      <th align="left">Actor action</th>
      <th align="left">System response</th>
    </tr>
  </thead>
  <tbody>
    <tr><td colspan="3"><strong>Variant A1 — Invalid odometer or monetary values (after step 3)</strong></td></tr>
    <tr><td align="center"><strong>A1.1</strong></td><td>---</td><td>Detects a negative or empty odometer reading or a non-positive quantity, price, or cost.</td></tr>
    <tr><td align="center"><strong>A1.2</strong></td><td>---</td><td>Blocks saving, highlights the invalid field, and displays an error message.</td></tr>
    <tr><td align="center"><strong>A1.3</strong></td><td>Corrects the invalid fields in the form.</td><td>Updates the form data and recalculates the missing monetary value (RB-04).</td></tr>
    <tr><td align="center"><strong>A1.4</strong></td><td>Submits the form again using the save button.</td><td>Returns to validation in step 3 of the main flow.</td></tr>
    <tr><td colspan="3"><strong>Variant A2 — Backdated entry (during steps 2–3, RB-05)</strong></td></tr>
    <tr><td align="center"><strong>A2.1</strong></td><td>Selects a date earlier than the date of the last saved entry.</td><td>Detects the earlier date (comparing only the date part) and shows a non-blocking warning banner in the form.</td></tr>
    <tr><td align="center"><strong>A2.2</strong></td><td>Changes the date to current or confirms saving with the selected date.</td><td>If changed, hides the warning; if confirmed, proceeds to validation in step 3 and saving in step 4.</td></tr>
    <tr><td colspan="3"><strong>Variant A3 — Incomplete or multi-fuel receipt reading (during step 2, UC08)</strong></td></tr>
    <tr><td align="center"><strong>A3.1</strong></td><td>Takes a photo of the receipt with the camera (photo URI kept in <code>rememberSaveable</code>).</td><td>The OCR module reconstructs receipt rows and detects fuel values; when multiple items appear on a receipt for a dual-fuel vehicle, it prompts the user to pick the right fuel.</td></tr>
    <tr><td align="center"><strong>A3.2</strong></td><td>Selects the fuel item (if multiple were detected), retakes the photo, or edits the fields manually (WF-11).</td><td>Fills in the recognized values in the form and recalculates the third monetary value in real time (RB-04).</td></tr>
    <tr><td align="center"><strong>A3.3</strong></td><td>Submits the completed form using the save button.</td><td>Returns to validation in step 3 of the main flow.</td></tr>
    <tr><td colspan="3"><strong>Variant A4 — Marking a missed refueling (during step 2, RB-02)</strong></td></tr>
    <tr><td align="center"><strong>A4.1</strong></td><td>Checks the option indicating the previous refueling was missed.</td><td>Marks the entry as starting a new consumption measurement cycle.</td></tr>
    <tr><td align="center"><strong>A4.2</strong></td><td>Submits the form using the save button.</td><td>Skips calculating average consumption (UC07, RB-02) and proceeds to saving in step 4.</td></tr>
  </tbody>
</table>
</div>

##### Use case UC10: Register operating expense

This scenario describes adding a vehicle maintenance cost (including a recurring expense) and optionally setting reminders by date and time or by odometer threshold.

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Element</th>
      <th align="left">Description</th>
    </tr>
  </thead>
  <tbody>
    <tr><td><strong>Identifier</strong></td><td>UC10</td></tr>
    <tr><td><strong>Name</strong></td><td>Register operating expense</td></tr>
    <tr><td><strong>Primary actor</strong></td><td>User</td></tr>
    <tr><td><strong>Goal</strong></td><td>Record an operating cost (repair, insurance, technical inspection, lease, other) with optional recurrence and the ability to schedule a reminder by date and time or odometer reading.</td></tr>
    <tr><td><strong>Preconditions</strong></td><td>The app is running and at least one active vehicle profile exists in the system.</td></tr>
    <tr><td><strong>Relationships</strong></td><td>«extend» UC11 — Configure reminders</td></tr>
    <tr><td><strong>Postconditions — success</strong></td><td>The expense is saved in the database, any time-based alarms are registered via <code>AlarmManager.setAndAllowWhileIdle()</code>, and service odometer thresholds are checked.</td></tr>
    <tr><td><strong>Postconditions — failure</strong></td><td>The expense is not saved. The system displays a message about missing or invalid form data.</td></tr>
  </tbody>
</table>
</div>

**Main flow UC10:**

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Step</th>
      <th align="left">Actor action</th>
      <th align="left">System response</th>
    </tr>
  </thead>
  <tbody>
    <tr><td align="center"><strong>1</strong></td><td>Opens the costs module and chooses to add a new expense.</td><td>Displays the expense form (category, amount, date, optional recurrence, and reminders section).</td></tr>
    <tr><td align="center"><strong>2</strong></td><td>Selects the expense category, enters the amount, date, optional recurrence (weeks / months / years and end date), and optionally a due date or target odometer reading for the next event.</td><td>Validates the fields and, when a future due date is entered, suggests a default reminder (7 days before at 09:00 or per Settings, RB-03).</td></tr>
    <tr><td align="center"><strong>3</strong></td><td>Optionally enables and configures reminders by date with hour and minutes or by odometer threshold (UC11).</td><td>Provides date editing, time selection (<code>TimePicker</code>), odometer threshold configuration, and adding further notifications.</td></tr>
    <tr><td align="center"><strong>4</strong></td><td>Submits the form using the save button.</td><td>Saves the expense in the local database (WF-10), registers time-based alarms in Android, and checks service odometer thresholds (<code>&lt;= 1 000 km</code>).</td></tr>
    <tr><td align="center"><strong>5</strong></td><td>---</td><td>Displays a save confirmation and refreshes the expense list.</td></tr>
  </tbody>
</table>
</div>

**Alternative and exception flows UC10:**

<div align="center">
<table>
  <thead>
    <tr>
      <th align="center">Step</th>
      <th align="left">Actor action</th>
      <th align="left">System response</th>
    </tr>
  </thead>
  <tbody>
    <tr><td colspan="3"><strong>Variant A1 — Registering an expense without reminders (during step 3)</strong></td></tr>
    <tr><td align="center"><strong>A1.1</strong></td><td>Leaves reminders turned off (e.g., for a one-off expense).</td><td>Skips notification configuration (UC11) and waits for submission.</td></tr>
    <tr><td align="center"><strong>A1.2</strong></td><td>Submits the form using the save button.</td><td>Saves the expense in the local database (WF-10) without scheduling notifications.</td></tr>
    <tr><td align="center"><strong>A1.3</strong></td><td>---</td><td>Proceeds to the save confirmation in step 5 of the main flow.</td></tr>
    <tr><td colspan="3"><strong>Variant A2 — Missing or invalid form data (after step 2)</strong></td></tr>
    <tr><td align="center"><strong>A2.1</strong></td><td>---</td><td>Detects missing required fields or an invalid amount during data validation.</td></tr>
    <tr><td align="center"><strong>A2.2</strong></td><td>---</td><td>Blocks proceeding and displays an error message in the form.</td></tr>
    <tr><td align="center"><strong>A2.3</strong></td><td>Fills in the missing fields and corrects invalid values.</td><td>Returns to validation in step 2 of the main flow.</td></tr>
    <tr><td colspan="3"><strong>Variant A3 — System notifications disabled when saving a reminder (before step 4)</strong></td></tr>
    <tr><td align="center"><strong>A3.1</strong></td><td>Submits an expense with an active reminder while notifications are disabled in Settings or the OS.</td><td>Shows a dialog asking whether to enable notifications immediately or save the reminder as inactive in the database.</td></tr>
    <tr><td align="center"><strong>A3.2</strong></td><td>Enables notifications or chooses to save as inactive.</td><td>In the first case, saves and schedules the alarm; in the second, saves the entry in the <em>Configured</em> state.</td></tr>
  </tbody>
</table>
</div>

### 3.2. Activity diagrams

Below are two UML activity diagrams showing the workflow, the division of roles across swimlanes (**User** and **System**), and the decision points for two use cases: registering a refueling (`UC05`) and registering an operating expense (`UC10`).

#### Activity diagram for registering a refueling (UC05)

The activity diagram shows refueling registration step by step across two swimlanes: **User** and **System**:

1. The process starts on the app's home screen.
2. The user chooses to add a new refueling, and the system opens the form with the vehicle's first fuel/energy source selected by default.
3. Next comes the decision on scanning a receipt:
   - if the user chooses to scan, they take a photo of the receipt (URI stored in `rememberSaveable`), and the system reconstructs rows via OCR. When a single matching fuel is found for a dual-fuel vehicle, it selects it automatically (`ocrNotice`); when there are multiple matches or no clear match, the user picks an item from the list. Once fields are filled, the photo can be retaken or edited manually (variant A3);
   - otherwise, the user enters the data manually right away.
4. When entering quantity or price, the system recalculates the cost; when entering cost, it recalculates the missing price or quantity. It also updates the estimated consumption preview live (for full-tank refuelings without a missed previous entry). If the selected date is earlier than the last entry, the system shows a non-blocking warning banner (variant A2).
5. Upon submitting the form, the system validates the fields (`odometer >= 0`, positive quantity, price, and cost):
   - on error, it displays a message in the form and returns for correction (variant A1);
   - when data is valid, it proceeds to save.
6. Finally, the system saves the entry inside a Room database transaction (the vehicle's current odometer is derived dynamically from saved entries and the initial odometer), checks service odometer thresholds (`<= 1 000 km`), displays a confirmation, and refreshes the view.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Activitydiagram1_en.png" alt="Activity diagram for registering a refueling (UC05)" width="880"></p>

<p align="center"><em>Activity diagram for registering a refueling (UC05, created by the author using Software Ideas Modeler).</em></p>

#### Activity diagram for registering an operating expense (UC10)

The second activity diagram shows adding an expense across the **User** and **System** swimlanes:

1. The user is in the costs module and chooses to add a new expense.
2. The system displays the form where the user enters the category, amount, and date. For `LEASING` and `OTHER`, recurrence is available (`WEEKLY`, `MONTHLY`, `YEARLY`, or `CUSTOM` with a unit and end date, defaulting to `MONTHLY`), and for `SERVICE`, an optional odometer threshold for the next service.
3. The system suggests a default reminder (7 days before the due date at 09:00 or per Settings). The user can add custom reminders with date, hour, and minute selection (`TimePicker`).
4. Upon submitting the form, the fields are validated:
   - on errors, the system displays a message (variant A2) and returns to the form for correction;
   - when data is valid, notification status is checked.
5. If notifications are disabled in the app or the Android 13+ system permission is missing, a dialog asks whether to enable them immediately or save the entry without scheduling an alarm (variant A3).
6. Finally, the system saves the expense and reminders in a Room database transaction, schedules active alarms via `AlarmManager.setAndAllowWhileIdle()`, checks service odometer thresholds (`<= 1 000 km`), displays a confirmation, and refreshes the list.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Activitydiagram2_en.png" alt="Activity diagram for registering an operating expense (UC10)" width="880"></p>

<p align="center"><em>Activity diagram for registering an operating expense (UC10, created by the author using Software Ideas Modeler).</em></p>

### 3.3. Sequence diagrams

Sequence diagrams show the order of message exchanges between the user, system components, and the Android operating system over the course of an operation.

#### Sequence diagram for registering a refueling (UC05)

Below is the refueling registration flow using synchronous and return messages. It includes optional receipt scanning with a retry loop (`opt` and `loop`) and two alternative paths after data validation (`alt`).

The main elements of the diagram are:

- `User` (_actor_) — initiates adding a refueling, scans a receipt, picks a fuel (if multiple match), and enters data;
- `FuelFormScreen` (_boundary_) — handles the form, preserves the photo URI in `rememberSaveable`, recalculates the dependent field, displays the non-blocking banner for backdated entries, and validates fields on save;
- `OcrHelper / ReceiptParser` (_control_) — reconstructs receipt rows from the photo and identifies fuel line items;
- `ConsumptionCalculator` (_control_) — calculates the live preview of average consumption for full-tank refuelings;
- `AppViewModel` (_control_) — triggers saving the refueling and checks service thresholds (`<= 1 000 km` when notifications are enabled);
- `MotoLogRepository` (_control_) — saves the refueling entry in an SQLite database transaction.

Interaction flow:

- The user chooses to add a new refueling, and the form screen displays the fields with the vehicle's first fuel/energy source selected by default.
- Optionally (`opt` fragment), the user triggers receipt scanning; `OcrHelper` reconstructs rows from the photo inside a loop (`loop`), and `FuelFormScreen` calls `ReceiptParser.parseAll()` to match the fuel item (automatically with `ocrNotice` if there is a single match, otherwise showing a selection dialog).
- The user enters or edits data, while `FuelFormScreen` recalculates the dependent field and computes the live consumption preview via `ConsumptionCalculator` (for full-tank refuelings without a missed previous entry). A non-blocking warning banner appears for dates earlier than the last entry.
- On submit, `FuelFormScreen.save()` validates the fields (`odometer >= 0`, positive quantity, price, and cost):
  - **a) Validation error:** the form displays a message and blocks saving.
  - **b) Valid data:** `AppViewModel.saveRefueling()` saves the entry inside a Room transaction through `MotoLogRepository`, then conditionally (if notifications are enabled) calls `checkOdometerReminders(vehicleId)` (threshold `<= 1 000 km`), and the form displays a confirmation and refreshes the view.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Sequencediagram1_en.png" alt="Sequence diagram for registering a refueling (UC05)" width="880"></p>

<p align="center"><em>Sequence diagram for registering a refueling (UC05, created by the author using Software Ideas Modeler).</em></p>

#### Sequence diagram for registering an expense and reminders (UC10)

Below is the message flow for adding an operating expense, configuring reminders by date or odometer reading, and later displaying local notifications. The diagram combines synchronous database writes with asynchronous alarm scheduling in Android and uses `break`, `opt`, and `loop` fragments.

The main elements of the diagram are:

- `User` (_actor_) — selects the expense category, enters data, optionally sets reminders, and receives notifications;
- `ExpenseFormScreen` (_boundary_): form screen that validates fields, suggests a default reminder time, and shows a dialog when notifications are disabled;
- `AppViewModel` (_control_): controller coordinating expense and reminder persistence, alarm registration, and odometer alert evaluation;
- `MotoLogRepository` (_control_): layer saving the expense, its details, and the reminder list inside an SQLite transaction, and advancing recurring reminders (`advanceRecurringReminderAfterFire`);
- `ReminderScheduler` / `OdometerReminderEvaluator` (_control_): modules scheduling alarms via `AlarmManager.setAndAllowWhileIdle()` and evaluating mileage thresholds (`<= 1 000 km`);
- `ReminderReceiver` / `BootReceiver` (_control_): receivers handling alarm triggers, advancing the next recurring date, and restoring alarms after a phone restart;
- `Android system` (_actor_): external system that registers alarms and displays local notifications.

Interaction flow:

- The user chooses to add a new expense and gets a form with a default active reminder (7 days before the due date at 09:00, or according to Settings).
- For the `LEASING` and `OTHER` categories, recurrence is available (`WEEKLY`, `MONTHLY`, `YEARLY`, or `CUSTOM` with a unit and end date); for the `SERVICE` category, there is a separate field for the next service mileage threshold (`<= 1 000 km`).
- After the user enters data, the screen validates it; if fields are empty or invalid (`break` fragment), it shows an error message and stops saving.
- When reminders exist and notifications are turned off in the app or the Android 13+ permission is missing, a dialog appears before saving asking whether to enable them or save without an alarm.
- Upon confirmation when editing an existing entry, `AppViewModel` cancels old alarms (`ReminderScheduler.cancel()`), and `MotoLogRepository` saves the expense and reminders in an SQLite transaction.
- When notifications are enabled, the controller loops (`loop`) and asks `ReminderScheduler` to set each future alarm via `AlarmManager.setAndAllowWhileIdle()`, then calls `checkOdometerReminders(vehicleId)` after saving.
- The form displays a save confirmation and refreshes the expense list.
- When the scheduled date and time arrive, `ReminderReceiver` (if notifications are enabled) displays a local notification, and for recurring reminders calls `advanceRecurringReminderAfterFire` to schedule the next date. After a device restart, `BootReceiver` calls `syncRecurringReminders()` and restores active alarms.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Sequencediagram2_en.png" alt="Sequence diagram of the expense and reminder registration process (UC10)" width="880"></p>

<p align="center"><em>Sequence diagram of the expense and reminder registration process (UC10, created in Software Ideas Modeler).</em></p>

### 3.4. State diagrams

Below are state diagrams for three selected objects in the app: the vehicle profile, the CSV export and import session, and the maintenance reminder. They show the states each object goes through and the events that trigger transitions between them.

#### Vehicle profile state diagram

A vehicle profile passes through several states in the app database depending on form validation and user actions:

1. It starts when a new entry is created (with optional photo selection and 1:1 cropping in `VehiclePhotoCropDialog`).
2. After valid data is saved, it immediately becomes the active vehicle on the home screen.
3. If required fields are missing or the license plate is a duplicate, it enters a validation error state and returns to the form after corrections (a power source used in refuelings is automatically preserved in the database on save).
4. When the user switches to another car, it becomes inactive; from the vehicle list it can be selected as active again or opened for editing.
5. In edit mode (with initial odometer locked), the user can change and crop the photo (the old file is deleted on save) or delete the profile after confirming in a dialog.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Statemachinediagram1_en.png" alt="Vehicle profile state diagram" width="820"></p>

<p align="center"><em>Vehicle profile state diagram (created in Software Ideas Modeler).</em></p>

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Initial state</th>
      <th align="left">Event / condition</th>
      <th align="left">Target state</th>
    </tr>
  </thead>
  <tbody>
    <tr><td>No profile</td><td>Add vehicle</td><td>Creating profile</td></tr>
    <tr><td>Creating profile / Editing profile</td><td>Select new photo</td><td>Cropping photo 1:1</td></tr>
    <tr><td>Cropping photo 1:1</td><td>Apply / Cancel</td><td>Creating profile / Editing profile</td></tr>
    <tr><td>Creating profile</td><td>Save [valid data]</td><td>Active</td></tr>
    <tr><td>Creating profile / Editing profile</td><td>Save [validation error or duplicate plate]</td><td>Validation error</td></tr>
    <tr><td>Validation error</td><td>Fix data</td><td>Creating profile / Editing profile</td></tr>
    <tr><td>Active</td><td>Select another vehicle</td><td>Inactive</td></tr>
    <tr><td>Inactive</td><td>Tap vehicle in list</td><td>Active</td></tr>
    <tr><td>Active / Inactive</td><td>Choose edit details</td><td>Editing profile</td></tr>
    <tr><td>Editing profile</td><td>Save valid changes or Cancel</td><td>Active / Inactive</td></tr>
    <tr><td>Editing profile</td><td>Choose delete vehicle</td><td>Delete confirmation</td></tr>
    <tr><td>Delete confirmation</td><td>Cancel</td><td>Editing profile</td></tr>
    <tr><td>Delete confirmation</td><td>Confirm [cascade delete and photo file removal]</td><td>Vehicle deleted</td></tr>
  </tbody>
</table>
</div>

#### CSV export and import session state diagram

The CSV file transfer session handles exporting history to the device and merging data from a backup (41 columns) in a single Room transaction:

1. For export, the user first picks the vehicle scope in a dialog, then chooses the destination in the system file picker (SAF) and saves the CSV file.
2. For import, the session opens the system file picker (SAF) directly; canceling returns to the idle state.
3. An empty or unreadable file immediately reports a read error; a valid file builds a preview showing the number of vehicles and entries to merge (new entries are inserted, and existing ones with the same `entry_id` are updated or skipped when identical).
4. During import, the app sets the loading state (`importingCsv = true`) and writes inside a database transaction (`withTransaction`).
5. The operation ends with a success message or a transfer error with transaction rollback.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Statemachinediagram2_en.png" alt="CSV export and import session state diagram" width="820"></p>

<p align="center"><em>CSV export and import session state diagram (created in Software Ideas Modeler).</em></p>

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Initial state</th>
      <th align="left">Event / condition</th>
      <th align="left">Target state</th>
    </tr>
  </thead>
  <tbody>
    <tr><td>Start CSV session</td><td>Trigger export or import</td><td>Idle</td></tr>
    <tr><td>Idle</td><td>Tap Export to CSV</td><td>Choosing export scope</td></tr>
    <tr><td>Choosing export scope</td><td>Cancel</td><td>Idle</td></tr>
    <tr><td>Choosing export scope / Idle</td><td>Confirm export / Tap Import from CSV</td><td>SAF file picker</td></tr>
    <tr><td>SAF file picker</td><td>Picker canceled</td><td>Idle</td></tr>
    <tr><td>SAF file picker</td><td>Choose CSV save location</td><td>Writing CSV file</td></tr>
    <tr><td>SAF file picker</td><td>Select non-empty CSV file</td><td>Reading and previewing CSV</td></tr>
    <tr><td>SAF file picker / Reading and previewing CSV</td><td>Empty file or read error</td><td>Transfer error</td></tr>
    <tr><td>Reading and previewing CSV</td><td>Preview ready</td><td>Awaiting confirmation</td></tr>
    <tr><td>Awaiting confirmation</td><td>Cancel</td><td>Idle</td></tr>
    <tr><td>Awaiting confirmation</td><td>Import [entry count &gt; 0]</td><td>Processing transaction</td></tr>
    <tr><td>Writing CSV file / Processing transaction</td><td>Write error [transaction rollback]</td><td>Transfer error</td></tr>
    <tr><td>Writing CSV file / Processing transaction</td><td>Save completed successfully</td><td>Completed successfully</td></tr>
    <tr><td>Transfer error / Completed successfully</td><td>Dismiss message</td><td>End CSV session</td></tr>
  </tbody>
</table>
</div>

#### Maintenance reminder state diagram

A maintenance reminder accompanies date-and-time expenses (and separately the service mileage threshold `<= 1 000 km`, evaluated on save with deduplication via `notifiedOdometerKeys`):

1. When creating an expense with a due date, the app suggests a default reminder (7 days earlier at 09:00, or according to Settings); before saving it can only be turned off, and after saving it can be edited.
2. After saving, the reminder is either scheduled via `AlarmManager.setAndAllowWhileIdle()` or stored as inactive (_Configured_), depending on notification settings.
3. When the specified date and time arrive, the system displays a local notification.
4. Recurring reminders (`WEEKLY`, `MONTHLY`, `YEARLY`, `CUSTOM` before `endDate`) compute the next occurrence after firing and return to the _Scheduled_ state. One-time reminders (and the final recurring one after reaching `endDate`) stay in the database and move to _Overdue_ once the time passes, until the user edits or deletes them.
5. The user can change a saved reminder's parameters at any time or delete it together with the expense.

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Statemachinediagram4_en.png" alt="Maintenance reminder state diagram" width="820"></p>

<p align="center"><em>Maintenance reminder state diagram (created in Software Ideas Modeler).</em></p>

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Initial state</th>
      <th align="left">Event / condition</th>
      <th align="left">Target state</th>
    </tr>
  </thead>
  <tbody>
    <tr><td>New expense</td><td>Set expense date</td><td>Suggested</td></tr>
    <tr><td>Suggested</td><td>Save [notifications enabled]</td><td>Scheduled</td></tr>
    <tr><td>Suggested</td><td>Save [notifications disabled]</td><td>Configured</td></tr>
    <tr><td>Suggested</td><td>Disable before saving</td><td>Canceled</td></tr>
    <tr><td>Configured</td><td>Enable notifications in Settings</td><td>Scheduled</td></tr>
    <tr><td>Configured / Scheduled / Overdue</td><td>Choose edit time</td><td>Edited</td></tr>
    <tr><td>Scheduled</td><td>Disable notifications in Settings</td><td>Configured</td></tr>
    <tr><td>Scheduled</td><td>Date and time reached</td><td>Triggered</td></tr>
    <tr><td>Scheduled</td><td>Due time passed without firing</td><td>Overdue</td></tr>
    <tr><td>Triggered</td><td>Next recurring date before <code>endDate</code></td><td>Scheduled</td></tr>
    <tr><td>Triggered</td><td>One-time or reached <code>endDate</code> [past due]</td><td>Overdue</td></tr>
    <tr><td>Scheduled / Overdue / Edited</td><td>Delete reminder or expense</td><td>Canceled</td></tr>
    <tr><td>Edited</td><td>Save [notifications enabled / disabled]</td><td>Scheduled / Configured</td></tr>
    <tr><td>Canceled</td><td>Close cycle</td><td>End of reminder</td></tr>
  </tbody>
</table>
</div>

---

## 4. Technical description of the system

This chapter covers the technical side of the Android app: the tech stack, layer breakdown, and minimum hardware and OS requirements. The app runs natively on the phone with a local database and no custom API server (the only optional network request handles manually submitting bug reports with screenshots through a Cloudflare Worker to GitHub Issues).

### 4.1. Technologies used

Because the app targets Android only, native Kotlin was chosen as the primary language. It makes working with system alarms and files straightforward and avoids cross-platform overhead. The UI is built with Material Design 3 (System, Light, and Dark modes plus Material Symbols `VectorDrawable` icons), and receipt scanning uses the _bundled_ variant of ML Kit v2, which does not depend on Google Play Services. Components are wired together with a lightweight manual dependency container (`AppContainer`).

| Area                       | Technology                                               | Purpose                                                                                                                                                                 |
| -------------------------- | -------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Language and concurrency   | Kotlin, Coroutines, Flow                                 | App logic, data models, and background tasks executed off the UI thread.                                                                                                |
| User interface             | Jetpack Compose, Material Design 3, Navigation, Coil     | Screens in light/dark/system themes, adaptive tablet layout, charts, form sheets, navigation, and vehicle photo cropping and loading.                                   |
| Database and preferences   | SQLite + Room 2.7.0 (schema v3), Jetpack DataStore       | Storage for vehicles, entries, and reminders (Room with query verification) and app settings (DataStore: language, theme, scale, accessibility, default reminder time). |
| Text recognition           | ML Kit Text Recognition v2 (bundled), FileProvider       | Reading fuel quantity, unit price, total cost, and fuel type from a receipt photo directly on the device.                                                               |
| Background notifications   | AlarmManager (`setAndAllowWhileIdle`), BroadcastReceiver | Scheduling due-date alerts, restoring them after a phone restart, and showing mileage warnings.                                                                         |
| Data exchange and security | CSV module, Storage Access Framework, BiometricPrompt    | Exporting and atomically importing entry history in CSV format (41 columns), and confirming data deletion with biometrics.                                              |
| Bug reporting (optional)   | Cloudflare Worker → GitHub Issues                        | Sending optional bug reports with up to 2 screenshots from the _More_ tab.                                                                                              |
| Build and testing          | Android Studio, Gradle, JUnit, Robolectric 4.16          | Building the app package and running tests for calculation logic, database, OCR parser, and Compose views (across 20 resolutions).                                      |

### 4.2. System architecture

The app follows the **MVVM** (_Model-View-ViewModel_) pattern, the mobile counterpart to classic MVC. This keeps view code separate from calculations and database writes, making changes and tests easier to maintain.

The codebase is split into four layers:

1. **Presentation layer:** Jetpack Compose screens (including `AdaptiveLayout`), the `AppViewModel` state holder, and receipt scanning (`OcrHelper`, `ReceiptParser`).
2. **Business logic layer:** UI-independent modules for validation (`Validation`), consumption and range calculations (`ConsumptionCalculator`, `ConsumptionWindows`, `VehicleRangeEngine`, `RangeEstimator`, `FuelLevelEstimator`), budget forecasting (`ForecastCalculator`, `AnalyticsPeriod`), recurrence (`RecurrenceSchedule`), mileage thresholds (`OdometerReminderEvaluator`), photo cropping (`PhotoCropMath`), and CSV encoding (`CsvCodec`).
3. **Data layer:** repositories (`MotoLogRepository`, `SettingsRepository`) and `CsvImporter`, handling reads and writes in the Room database and DataStore settings.
4. **System integration and dependencies:** Android notification handling (`ReminderScheduler`, `ReminderReceiver`, `BootReceiver`, `Notifications`), optional bug reporting (`BugReporter`), and the manual `AppContainer` providing instances to the other layers.

When the user performs an action, the screen passes an event to the `ViewModel`, which validates input or runs calculations in the logic layer and delegates database writes to the repository in the background. When data changes in the database, `Flow` and `StateFlow` streams update the views automatically. For expenses with due dates, the notification module also schedules a system alarm and restores it after a phone restart.

### 4.3. Hardware and environment requirements

- **Operating system:** Android 12.0 (API 31) or newer.
- **Minimum hardware requirements:**
  - 64-bit ARM64 processor,
  - at least 3 GB RAM (4 GB RAM recommended for smooth OCR operation),
  - at least 100 MB free internal storage (enough for the app with the bundled OCR model, vehicle profiles with photos, the entry database, and CSV backups),
  - touchscreen at least `320 dp` wide (narrower screens are blocked with a notice),
  - optional rear camera, min. 8 MP with autofocus (needed only for receipt scanning).
- **System dependencies and permissions:**
  - no Google Play Services required for OCR (`bundled`),
  - _Storage Access Framework_ for CSV export/import and the system _Photo Picker_ for vehicle photos and screenshots (no broad storage access),
  - camera access via the system `TakePicture` intent and _FileProvider_ only while scanning a receipt (with `ActivityNotFoundException` handling),
  - system backup disabled (`android:allowBackup="false"` and exclusion rules in `backup_rules.xml` / `data_extraction_rules.xml`).

| Permission                                  | Type / when requested                                                                             | Why it is needed                                                                                                                                  |
| ------------------------------------------- | ------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| `android.permission.POST_NOTIFICATIONS`     | Runtime (Android 13+ / API 33+), requested only when enabling notifications or setting a reminder | Showing local time-based reminders and mileage alerts (`<= 1000 km`).                                                                             |
| `android.permission.RECEIVE_BOOT_COMPLETED` | Automatic (at install)                                                                            | Restoring scheduled alarms via `BootReceiver` after a phone restart.                                                                              |
| `android.permission.INTERNET`               | Automatic (at install)                                                                            | Used solely for the optional manual _More → Report issue_ form (with up to 2 screenshots) via Cloudflare Worker.                                  |
| `android.permission.USE_BIOMETRIC`          | Automatic (bundled by `androidx.biometric:biometric:1.1.0`)                                       | Identity confirmation via `BiometricPrompt` (fingerprint / strong biometrics or device PIN/pattern/password) before _Settings → Delete all data_. |

**Permissions the app intentionally does not request:** `CAMERA` (camera is opened via system `TakePicture`), `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` / `READ_MEDIA_IMAGES` (uses SAF and Photo Picker), `SCHEDULE_EXACT_ALARM` (uses `AlarmManager.setAndAllowWhileIdle()`), and location permissions (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`).

---

## 5. Data structure and models

App data is stored in a relational SQLite database managed by Room (schema version **3**, with `MIGRATION_1_2` and `MIGRATION_2_3`). The `motolog.db` file lives in the app's private directory on the device, keeping vehicle history available offline with referential integrity across entries.

### 5.1. Data model

The database contains **11 tables** grouped into three areas (the full DBML schema is in **[README/dbdiagram.txt](README/dbdiagram.txt)**):

**Vehicles and entry history**

- `vehicle`: vehicle profiles with make, model, unique license plate, year, initial odometer, optional photo, and timestamps;
- `power_source`: power sources assigned to a vehicle, with drive type (unique per vehicle), tank or battery capacity, and reference consumption;
- `entry`: shared base history table linking to the vehicle, entry type, date, optional odometer reading, total cost (in minor currency units / grosze), note, and timestamps;
- `refueling`: refueling and charging details, including selected power source, fuel or energy amount, unit price (in grosze), full-tank flag, and skipped-previous-refueling flag.

**Operating expenses and their subtypes**

- `expense`: common fields for every expense, storing category and cost name or title;
- `policy`: insurance policies with insurer, policy number, expiration date, and annual policy flag;
- `inspection`: technical inspections with inspection station name and next inspection date;
- `service`: repairs and servicing with subcategory (one of ten), workshop, optional parts and labor cost split, and next service date and mileage;
- `leasing`: installments and commitments with current installment number, total installments, next payment date, recurrence, plus v2 migration fields (`intervalMonths`, `endDate`) and v3 field (`intervalUnit`);
- `other_expense`: custom expenses with planned next date, recurrence, plus v2 migration fields (`intervalMonths`, `endDate`) and v3 field (`intervalUnit`).

**Reminders**

- `reminder`: notifications linked to expenses, storing reminder text, trigger date, and trigger time.

#### Entity-relationship diagram (ERD)

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/PUM_diagram.png" alt="Entity-relationship diagram (ERD)" width="880"></p>

<p align="center"><em>Entity-relationship diagram (ERD), PUM version (author's own work).</em></p>

#### Key specification and relationship description

Four core tables (`vehicle`, `power_source`, `entry`, and `reminder`) have their own `id` primary key (AUTOINCREMENT). The remaining detail tables (`refueling`, `expense`, and the five expense subtypes) use `entryId` as both primary key and foreign key, enforcing a one-to-one relationship.

Foreign keys define the relationships between tables:

- `vehicle(id)` → `power_source(vehicleId)`: 1:N relationship (at most two distinct power sources per vehicle);
- `vehicle(id)` → `entry(vehicleId)`: 1:N relationship (entry history assigned to a vehicle);
- `entry(id)` → `refueling(entryId)` and `entry(id)` → `expense(entryId)`: 1:1 relationships (each entry has exactly one detail record);
- `power_source(id)` → `refueling(sourceId)`: 1:N relationship (`ON DELETE RESTRICT` prevents deleting a power source that has refueling history);
- `expense(entryId)` → `policy`, `inspection`, `service`, `leasing`, and `other_expense`: 1:1 relationship via `entryId` to the chosen expense subtype;
- `expense(entryId)` → `reminder(entryId)`: 1:N relationship (one expense can have multiple reminders).

All other relationships use cascading deletes (`ON DELETE CASCADE`), so deleting a vehicle or entry automatically removes its associated detail records and reminders.

#### Data normalization

The schema satisfies third normal form (**3NF**), avoiding duplicated data and simplifying edits:

1. **1NF**: every cell holds a single value and tables have unique primary keys; power sources are therefore placed in a separate `power_source` table instead of inside `vehicle`.
2. **2NF**: all columns depend on the entire primary key; each table uses a single-column key (`id` or `entryId`), so no partial dependencies exist.
3. **3NF**: no transitive dependencies between non-key columns; expense subtypes are split into separate 1:1 tables without unused null columns, and derived values (average consumption, range, forecasts) are computed on the fly in the app instead of stored in the database.

### 5.2. UML class diagram

The UML class diagram shows the app's object structure across the presentation layer, business logic, data layer, system integration, and domain model with enums. For readability, it focuses on the main classes, objects, and enumerations, omitting helper result types and converters (`RangeSummary`, `FuelLevelEstimate`, `VehicleRangeSnapshot`, `ParsedReceipt`, `SourceRange`, `WindowStats`, `OdometerReminderAlert`, `EntryWithDetails`, `Converters`, `Mappers`, `DateUtils`).

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Classdiagram2_en.png" alt="UML class diagram of the MotoLog app" width="720"></p>

<p align="center"><em>UML class diagram of the MotoLog app (created in Software Ideas Modeler).</em></p>

#### Detailed description of classes, objects, and enumerations

Diagram elements are grouped by the four app layers and the domain model:

**Presentation layer and UI services (blue)**

1. **Class `AppViewModel`:** state controller (`AndroidViewModel`) exposing `StateFlow` streams (vehicle list, active vehicle, entries, reminders, settings) and handling user actions from Compose screens.
2. **Objects `OcrHelper` and `ReceiptParser`:** called by `FuelFormScreen`. `OcrHelper` recognizes text from a receipt using ML Kit and reconstructs lines (`reconstructLines`), while `ReceiptParser` extracts quantity, price, total cost, and fuel type (`parseAll`).
3. **Object `BugReporter`:** called by `BugReportDialog`. Sends optional bug reports (description and up to 2 screenshots) through a Cloudflare Worker to GitHub Issues.

**Business logic layer (yellow)**

4. **Object `Validation`:** provides helper validation rules for a vehicle and its power sources (minimum 1, maximum 2 sources).
5. **Objects `ConsumptionCalculator` and `ConsumptionWindows`:** compute average consumption between full refuelings separately for each power source over the _Last_, _Last 3_, and _All_ windows (`compute`, `consumptionByEntry`, `intervals`).
6. **Objects `VehicleRangeEngine`, `RangeEstimator`, and `FuelLevelEstimator`:** run the two-phase range balance (`SINGLE`, `PHEV`, `LPG_HYBRID`, `GENERIC_MULTI`) and estimate current fuel level from driving pace (`evaluate`, `estimate`).
7. **Objects `ForecastCalculator`, `AnalyticsPeriod`, and `RecurrenceSchedule`:** calculate monthly cost forecasts, analytics time ranges, and next recurring dates (`WEEKLY`, `MONTHLY`, `YEARLY`, `CUSTOM` with `endDate`).
8. **Objects `OdometerReminderEvaluator`, `PhotoCropMath`, and `CsvCodec`:** evaluate service alerts (`ODOMETER_LEAD_KM = 1000L`, `DAYS_THRESHOLD = 30L`), compute 1:1 photo crop math, and encode/decode the 41 CSV columns (`export`, `parse`).

**Data layer and dependency container (purple)**

9. **Class `AppContainer`:** lightweight DI container created at startup in `MotoLogApp`, exposing `MotoLogDatabase`, `MotoLogRepository`, and `SettingsRepository`.
10. **Class `MotoLogRepository`:** holds a reference to `MotoLogDatabase` (11 Room DAOs), maps entities to domain models, and manages transactions for saving (`saveRefueling`, `saveExpense`), deleting, and advancing recurring reminders (`syncRecurringReminders`, `advanceRecurringReminderAfterFire`).
11. **Class `SettingsRepository`:** stores user preferences in `Jetpack DataStore` (`activeVehicleId`, `reminderLeadDays`, `reminderHour`, `reminderMinute`, `notificationsEnabled`, `notificationPermissionAsked`, `onboardingCompleted`, `notifiedOdometerKeys`, `AppLanguage`, `ThemeMode`, `UiScale`, `AccessibilitySettings`). **Jetpack DataStore** is used instead of legacy `SharedPreferences` — it is Google's recommended successor that safely handles concurrent writes (Coroutines/`Flow`) and does not block the UI thread. All stored values are simple primitive types plus one small `Set<String>` (no JSON blobs, lists, or large objects).
12. **Class `CsvImporter`:** uses `CsvCodec` and `MotoLogRepository` to build a file preview and run an atomic merge import inside a Room transaction (`withTransaction`).

**System integration (orange)**

13. **Objects `ReminderScheduler` and `Notifications`:** schedule and cancel alarms via `AlarmManager.setAndAllowWhileIdle()` and display local notifications.
14. **Receivers `ReminderReceiver` and `BootReceiver` (`<<BroadcastReceiver>>`):** handle alarm triggers (including advancing the next recurring date) and restore the notification schedule after a phone restart.

**Domain model and enumerations (green)**

15. **Class `Vehicle`:** vehicle profile (`id`, `make`, `model`, `plate`, `year`, `initialOdometer`, `photoPath: String?`, `sources: List<PowerSource>`).
16. **Class `PowerSource`:** single power source (`id`, `vehicleId`, `kind: FuelKind`, `capacity`, `consumption`).
17. **Class `Entry`:** shared history entry (`id`, `vehicleId`, `type: EntryType`, `date`, `odometer: Long?`, `cost`, `note: String?`, `refueling: RefuelingDetail?`, `expense: ExpenseDetail?`, `reminders: List<Reminder>`).
18. **Class `RefuelingDetail`:** refueling or charging details (`sourceId`, `amount`, `unitPrice`, `full`, `skippedPrevious`).
19. **Class `Reminder`:** reminder attached to an expense (`id`, `entryId`, `name`, `date`, `time`).
20. **Class `ExpenseDetail` and subtype detail classes:** `ExpenseDetail` (`category: ExpenseCategory`, `name`) holds optional objects for the five categories: `PolicyInfo` (`insurer: String?`, `policyNumber: String?`, `validUntil: Long?`, `annual: Boolean`), `InspectionInfo` (`station: String?`, `nextDate: Long?`), `ServiceInfo` (`serviceCategory: ServiceCategory`, `workshop: String?`, `partsCost: Long?`, `laborCost: Long?`, `nextDate: Long?`, `nextOdometer: Long?`), `LeasingInfo` (`installmentNo: Int?`, `installmentsTotal: Int?`, `nextDate: Long?`, `recurrence: Recurrence`, `intervalMonths: Int`, `endDate: Long?`, `intervalUnit: RecurrenceUnit`), and `OtherInfo` (`nextDate: Long?`, `recurrence: Recurrence`, `intervalMonths: Int`, `endDate: Long?`, `intervalUnit: RecurrenceUnit`).
21. **Enumerations (`<<enumeration>>`):** `FuelKind` (5 values), `EntryType` (`REFUELING`, `EXPENSE`), `ExpenseCategory` (5 values), `ServiceCategory` (10 service subcategories), `Recurrence` (`NONE`, `WEEKLY`, `MONTHLY`, `YEARLY`, `CUSTOM`), and `RecurrenceUnit` (`WEEKS`, `MONTHS`, `YEARS`).

#### Relationships and multiplicities on the class diagram

- **Composition in DI and controller:** `AppContainer` creates one instance each of `MotoLogDatabase`, `MotoLogRepository`, and `SettingsRepository` (`1` to `1`); `AppViewModel` creates `CsvImporter` (`1` to `1`).
- **Aggregation:** `AppViewModel` uses `MotoLogRepository` and `SettingsRepository` (`1` to `1`), and `CsvImporter` holds a reference to `MotoLogRepository` (`1` to `1`).
- **Composition in the domain model:** `Vehicle` owns `1` to `2` `PowerSource` objects; `Entry` contains an optional `RefuelingDetail` or `ExpenseDetail` (`0..1`) and a list of `Reminder` (`0..*`); `ExpenseDetail` holds an optional detail object for the selected category (`0..1`).
- **Association:** `MotoLogRepository` references the injected `MotoLogDatabase` (`1` to `1`); `Vehicle` collects `Entry` items (`1` to `0..*`); `RefuelingDetail` points to `PowerSource` (`0..*` to `1`), and model classes point to their respective enums (`PowerSource` → `FuelKind`, `Entry` → `EntryType`, `ExpenseDetail` → `ExpenseCategory`, `ServiceInfo` → `ServiceCategory`, and both `LeasingInfo` and `OtherInfo` → `Recurrence` and `RecurrenceUnit` with `0..*` to `1` multiplicity).
- **Dependency (`<<use>>`):** the diagram shows the main dependencies (`AppViewModel` → `CsvCodec`, `OdometerReminderEvaluator`, `ReminderScheduler`, `Notifications`; `CsvImporter` → `CsvCodec`; `MotoLogRepository` → `RecurrenceSchedule`; `ReminderScheduler` → `ReminderReceiver`; `ReminderReceiver` → `Notifications`; `BootReceiver` → `ReminderScheduler`). For readability, long cross-layer arrows are omitted: `ReminderReceiver` / `BootReceiver` → `AppContainer` (`MotoLogRepository`, `SettingsRepository`), `ReminderReceiver` → `ReminderScheduler`, `ReceiptParser` / `Validation` → `FuelKind`, and calls from `FuelFormScreen` (`OcrHelper`, `ReceiptParser`) and `BugReportDialog` (`BugReporter`).

---

## 6. User interface (GUI) design — conceptual stage

This chapter presents the conceptual user interface design (based on Material Design 3), seven connected screen mockups, and how navigation works between them.

### 6.1. Interface characteristics and interaction principles

The main goal of the screen design is to cut down the number of steps needed to add an entry. From anywhere on the bottom navigation bar and directly from the vehicle dashboard, the user can open the add flow with one tap on the "+ Add" button. Forms group fields in a logical order, suggest sensible defaults, and calculate unit fuel price live from quantity and total cost.

Several consistent interaction rules guided the interface design:

- **Error checking without losing input**: failing a check (such as entering an odometer value lower than the previous one or leaving the amount blank) stops saving and displays a message beneath the invalid field while keeping all other entered values intact.
- **Receipt scanner at the start of the form**: OCR reading is available before manual field editing; after scanning a receipt, the user can retake the photo or continue to fill in missing data (most commonly the odometer reading).
- **Date- or mileage-based reminders**: the app supports due dates with hour and minute pickers (default `09:00`) as well as mileage alerts `<= 1 000 km` before the next service.
- **Confirmation after saving**: after a valid save, the app returns to the home screen, shows a summary banner for the new entry, and immediately updates range and history.

The app supports light, dark, and system themes; the conceptual mockups use the light palette, with yellow callouts next to the screens briefly explaining buttons, messages, and behavior.

### 6.2. View specification and conceptual GUI mockups

The set covers seven connected screens used by the **User** actor across two main flows: refueling registration (`UC05` with scan `UC08`, linked to `WF-02` and `WF-11`) and adding an expense with a reminder (`UC10`, `UC11`, linked to `WF-05` and `WF-06`).

> **Initial hand-drawn MD3 sketches (phones and tablet):** hand-sketched Material Design 3 screens and components are available in the PDF file:
>
> <a href="README/Zdjecia_diagramy/Dominik%20Kura%C5%9B.pdf" target="_blank"><img src="https://img.shields.io/badge/Open-Dominik%20Kuraś.pdf%20(MD3%20Sketches)-BDF56F?style=for-the-badge&logo=adobeacrobatreader&logoColor=17270B" alt="Open Dominik Kuraś.pdf"></a>

| View                   | Elements on the mockup                                                                                                                                          | Behavior and transitions                                                                                                                                                               |
| ---------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **W-01** Home screen   | Vehicle selector, green confirmation banner, range card, cost and mileage tiles, nearest reminder, 3 latest entries, "+ Add" button, and bottom navigation bar. | "+ Add" opens the entry menu (W-02); "All >" next to latest entries and the "History" tab on the bottom bar go to history (W-05). A confirmation banner appears after saving an entry. |
| **W-02** Add menu      | Dimmed dashboard, sheet with "Refueling" and "Expense" cards, category shortcuts ("Service", "Inspection", "Policy", "Other"), "Cancel".                        | "Refueling" opens W-03, "Expense" or a shortcut opens W-04, and "Cancel" returns to W-01.                                                                                              |
| **W-03a** OCR scanner  | Receipt preview, extracted values (quantity, price, cost, date), missing-odometer warning, "Use in form", "Retake photo", "Cancel".                             | Launched at the start of W-03 before field editing. "Retake photo" repeats the scan; "Use in form" fills the values into W-03.                                                         |
| **W-03** Refueling     | Date, "Scan receipt (OCR)", backdated-entry warning, fuel source, odometer, quantity, cost, toggles, note, "Save", "Cancel".                                    | A valid save returns to W-01 and updates W-05. An invalid odometer keeps the user on W-03 and preserves entered fields.                                                                |
| **W-04** Expense       | Category, name, amount, date, next due date, mileage threshold, reminder, note, "Add expense", "Cancel".                                                        | Saving adds the cost and reminder, then returns to W-01. An empty amount blocks saving and highlights the field.                                                                       |
| **W-05** Entry history | Vehicle selector, category filters, cost summary, entry list, bottom navigation bar.                                                                            | Filters narrow the list; the new entry appears at the top. Tapping an item opens it for editing.                                                                                       |
| **W-06** Reminders     | Due-date cards: overdue (red), upcoming soon (orange), and future (blue and gray) showing date or km threshold.                                                 | Tapping a card opens the linked expense in W-04; the bottom bar lets the user return to W-01 or W-05.                                                                                  |

<div align="center">
<table>
  <tr>
    <th align="center">W-01 Home screen</th>
    <th align="center">W-02 Add menu</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w01_ekranglowny_en.png" alt="W-01" width="400"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w02_menudodawania_en.png" alt="W-02" width="400"></td>
  </tr>
</table>
<p><em>Mockups of the home screen (W-01) and entry type selection menu (W-02) (created in Software Ideas Modeler).</em></p>
</div>

<div align="center">
<table>
  <tr>
    <th align="center">W-03a OCR scanner</th>
    <th align="center">W-03 Refueling</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w03a_skanerocr_en.png" alt="W-03a" width="400"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w03_formularztankowania_en.png" alt="W-03" width="400"></td>
  </tr>
</table>
<p><em>Mockups of the receipt scanner (W-03a) and refueling form (W-03) (created in Software Ideas Modeler).</em></p>
</div>

<div align="center">
<table>
  <tr>
    <th align="center">W-04 Expense</th>
    <th align="center">W-05 Entry history</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w04_formularzwydatku_en.png" alt="W-04" width="400"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w05_historiawpisow_en.png" alt="W-05" width="400"></td>
  </tr>
</table>
<p><em>Mockups of the expense form (W-04) and entry history (W-05) (created in Software Ideas Modeler).</em></p>
</div>

<p align="center"><img src="README/Zdjecia_diagramy/diagramy/Mobileapp_w06_listaprzypomnien_en.png" alt="W-06 Maintenance reminders list" width="520"></p>

<p align="center"><em>W-06: Maintenance reminders list (created in Software Ideas Modeler).</em></p>

### 6.3. Navigation, interactions, and scenario verification

Navigation uses two mechanisms: a persistent bottom tab bar ("Home", "History", "Analytics", "More") for browsing data, and the "+ Add" button to start creating a new entry. Tapping "+ Add" on W-01 opens the W-02 sheet, from which the user goes to refueling (`W-01 → W-02 → W-03 ↔ W-03a → W-01`) or expenses (`W-01 → W-02 → W-04 → W-01`). In every form, "Cancel" or the close icon aborts the action and returns to the dashboard without saving changes.

Key tasks are performed through the interface as follows:

- **Refueling registration with receipt scan**: at the very start of W-03, before manual editing, the user can launch the W-03a scanner, retake the photo if needed, and after transferring the extracted total and quantity, type in the missing odometer reading and tap "Save refueling". The system calculates the price per liter, updates estimated range, and returns to W-01.
- **Expense registration with reminder**: after selecting a category in W-02, form W-04 opens. Entering a future date automatically suggests a reminder 7 days earlier (optionally paired with a mileage threshold). Once saved, the cost appears in history W-05 and the due date shows up on list W-06.
- **Browsing and filtering data**: on W-05, category buttons filter the entry list immediately, and on W-06, card colors distinguish urgent items from distant due dates.

| Check                                                                                        | Expected result on the mockup                                                                                                                     |
| -------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| The user goes from W-01 via "+ Add" to W-03, enters valid data, and saves the refueling.     | W-01 shows a confirmation banner and the new entry, which also appears at the top of history in W-05.                                             |
| At the start of W-03, the user scans a receipt (OCR), but the photo has no odometer reading. | W-03a displays the extracted fields with a missing-odometer warning; "Use in form" moves data to W-03 so the user can enter the mileage manually. |
| In W-03, an odometer reading lower than the previous one is entered when saving.             | The form stays on W-03, highlights the odometer field in red, and keeps the entered quantity, cost, and note.                                     |
| In W-04, the amount field is left empty and the user taps save expense.                      | Saving is blocked on W-04 and an error message appears under the empty amount field.                                                              |
| In W-04, the user enters a future next-service date and mileage threshold.                   | W-04 defaults to suggesting a reminder 7 days before the due date; after saving, it appears on list W-06.                                         |
| In W-03 or W-04, the user taps "Cancel".                                                     | The app returns to W-01 without saving the entry and without changing summaries.                                                                  |

---

## 7. Implementation of key mechanisms

The main domain and system modules of the application are described below:

### 7.1. Range and consumption engine

- **`ConsumptionCalculator` and `ConsumptionWindows`:** average consumption is calculated exclusively between full refills, separately for each fuel source in the vehicle, as a distance-weighted average across three time windows: _Last_, _Last 3_, and _All_. The flag for skipping the previous refill breaks the old cycle and starts a new measurement without skewing the statistics.
- **`VehicleRangeEngine` and `FuelLevelEstimator`:** a two-phase energy balance for `SINGLE`, `PHEV`, `LPG_HYBRID`, and `GENERIC_MULTI` modes. In a plug-in hybrid, the battery is discharged first (pure EV and fuel cycles are counted separately; when only charging history exists, petrol consumption remains undefined). For LPG + petrol, the first phase accounts for the real tank capacity (~80% or the largest full refill) together with warm-up petrol, and once gas runs out it switches to petrol only. On the _Home_ screen, the fuel level is estimated on an ongoing basis from the daily driving pace (180-day window).

### 7.2. Recurring expenses and hybrid notifications

- **`RecurrenceSchedule`:** supports `WEEKLY`, `MONTHLY`, `YEARLY`, and `CUSTOM` recurrence (every N `weeks`, `months`, or `years`, plus an optional `endDate`). After a recurring reminder fires, `ReminderReceiver` automatically calculates and schedules the next date until the end date or final installment.
- **`ReminderScheduler`, `BootReceiver`, and `OdometerReminderEvaluator`:** time-based alarms are scheduled with `AlarmManager.setAndAllowWhileIdle()` and restored after a device reboot. In parallel, the app checks odometer thresholds from `ServiceInfo.nextOdometer` and triggers alerts and warnings on the _Home_ / _Reminders_ screens when `<= 1000 km` remain until the next service or the threshold has been passed.

### 7.3. Offline receipt OCR scanning

- **`OcrHelper` and `ReceiptParser`:** bundled ML Kit Text Recognition v2 launched from the camera via `TakePicture` and `FileProvider` (removing temporary files after each scan). Geometric row reconstruction using Y/X coordinates merges the left and right receipt columns, filters out tax and store lines (VAT, PTU, Change, Cash, coffee, hot dog, washer fluid), fixes common OCR errors, and handles multiple fuels on a single receipt (for a dual-fuel car, it opens an MD3 selection dialog).

### 7.4. Lossless CSV export and atomic import

- **`CsvCodec` and `CsvImporter`:** UTF-8 format with a `;` separator, dates as `epochDay`, amounts in minor currency units (grosze), and a list of reminders (`name~epochDay~HH:mm`) across **41 columns**. Import first builds a preview (number of vehicles and entries) and then performs an atomic merging write inside a single Room transaction (`withTransaction`).

### 7.5. 1:1 photo cropping and optional bug reporting

- **`PhotoCropMath` and `VehiclePhotoCropDialog`:** a full-screen 1:1 cropper in MD3 operated with pan and pinch-to-zoom gestures, featuring a dimmed backdrop (_scrim_) outside the frame and a rule-of-thirds grid. It saves the final `1024×1024` JPEG image to `files/vehicles/` and launches whenever a new photo is selected. In Accessibility mode, step buttons are also available.
- **`BugReporter` and `BugReportDialog`:** optional bug reporting in the _More_ tab (description plus up to 2 screenshots from the gallery) sent through a Cloudflare Worker to GitHub Issues with authentication handled on the Worker side.

---

## 8. Application user interface showcase

The app interface is built on **Material Design 3** (**System / Light / Dark** themes), Material Symbols vectors (`VectorDrawable`), live **Polski / English** language switching without restart, UI scaling (**88% / 100% / 115%**), **Accessibility** mode, and an adaptive tablet layout (`>= 600 dp` with a side `NavigationRail` and **Master-Detail** view; minimum supported width `320 dp`).

Main views and user flows:

- **Guided tutorial ("Instructor") and Empty garage (`TutorialOverlay`, `EmptyGarageScreen`):** a built-in **12-step spotlight guide** that switches tabs automatically and highlights the target element on screen. It runs on first launch and on demand from _More_ or _Settings_. When no vehicle is saved yet, the app shows a simple empty garage screen with _Add vehicle_ or _Import history (CSV)_ actions.
- **Home (`HomeScreen`):** vehicle selector at the top, a large clickable range card with a circular `%` indicator, monthly spending and odometer tiles, a conditional _Next due date_ bar (`<= 30 days` or `<= 1000 km`), and recent entries (5 on phone / 10 on tablet) with calculated consumption.
- **Add/edit vehicle and 1:1 photo cropper (`VehicleFormScreen`, `VehiclePhotoCropDialog`):** preview of the selected photo, full-screen 1:1 MD3 cropper with pan and pinch-to-zoom gestures when picking a new photo (with a dimmed _scrim_ outside the frame and a rule-of-thirds grid), unique registration plate validation, and 1 or 2 fuel sources.
- **Add refill and OCR (`FuelFormScreen`):** receipt scanner at the top of the form, fuel source selector, live calculation of the third value from any two inputs, and a locked _Average consumption_ field computed on the fly.
- **Add expense and reminders (`ExpenseFormScreen`):** 5 categories, custom recurrence, quick reminder chips, auto-scroll when adding a custom date, and an MD3 time picker.
- **History (`HistoryScreen`):** 7 category filters (including `Leasing` and `Other`), a `Filters` button opening a minimalist sheet with 4 sorting modes and date range selection (`MotoLogDateRangeDialog` with a single-line `From - To` header), the `All vehicles` toggle inside the redesigned top selector with vehicle badges on entries, active filter summary inside the `VISIBLE ENTRIES` card, pagination of 30 entries per batch, and a Master-Detail layout on tablet. Tapping `Filters` collapses the expanded selector first.
- **Analytics (`AnalyticsScreen`, `AnalyticsMonthDetailSheet`):** single vehicle / all vehicles toggle, current month card, next month forecast, cost charts (3/6/12/Custom) and consumption charts per source, categories, and vehicle comparison. Tapping a month or day bar opens an adaptive detail view (an ~88% height bottom sheet on phone, a centered dialog on tablet) with fuel, vehicle, and category breakdowns plus a direct jump to History sorted by highest cost (`COST_DESC`).
- **Range calculator (`CalculatorScreen`):** two-phase cockpit, consumption windows, `±10/50/100 km` buttons locked from going below the last odometer reading, manual consumption override, and a trip planner.
- **More, Settings, and permissions (`MoreScreen`, `SettingsScreen`, `RemindersScreen`, `PermissionCheckDialog`):** list of all reminders and odometer alerts, CSV export/import, _Report an issue_, _Privacy policy_, language/theme/scale/accessibility settings, and clearing all data with biometric confirmation. The app also checks every 30 days or 300 launches whether notification permission (`POST_NOTIFICATIONS`) is missing, offering a direct jump to system settings or a permanent *Don't show again* option.

### 8.1. Step-by-step tutorial (12 screens)

The tutorial runs directly on top of the real app screens. It dims the rest of the view, cuts out a highlighted frame around the specific button or card, and navigates to the appropriate tab automatically.

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">1. Initial setup</th>
    <th align="center" width="25%">2. Vehicle selector</th>
    <th align="center" width="25%">3. Range on Home</th>
    <th align="center" width="25%">4. Expenses and odometer</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/1.jpg" alt="Step 1: Initial setup" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/2.jpg" alt="Step 2: Vehicle selector" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/3.jpg" alt="Step 3: Range on Home" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/4.jpg" alt="Step 4: Expenses and odometer" width="180"></td>
  </tr>
  <tr>
    <td align="center">At the very start, choose the app language and theme (system, light, or dark).</td>
    <td align="center">The top bar switches vehicles (and in History, the whole garage), adds new profiles, and edits the current one.</td>
    <td align="center">The range card shows estimated kilometers and fuel level. It also accounts for days since the last entry.</td>
    <td align="center">Below the range card, you see current month costs, the latest odometer reading, and the nearest reminder.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">5. Add entry</th>
    <th align="center" width="25%">6. History</th>
    <th align="center" width="25%">7. History filters</th>
    <th align="center" width="25%">8. Range calculator</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/5.jpg" alt="Step 5: Add entry" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/6.jpg" alt="Step 6: History" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/7.jpg" alt="Step 7: History filters" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/8.jpg" alt="Step 8: Range calculator" width="180"></td>
  </tr>
  <tr>
    <td align="center">The plus button opens quick entry for a refill (including OCR receipt scanning) or an expense.</td>
    <td align="center">All refills and expenses appear here. Tapping an item opens edit or delete options.</td>
    <td align="center">Filter by category, and use the Filters button to set sorting and the date range.</td>
    <td align="center">The calculator computes the exact range for the entered odometer reading.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">9. Analytics</th>
    <th align="center" width="25%">10. Reminders</th>
    <th align="center" width="25%">11. More</th>
    <th align="center" width="25%">12. Settings</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/9.jpg" alt="Step 9: Analytics" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/10.jpg" alt="Step 10: Reminders" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/11.jpg" alt="Step 11: More" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Instruktaz/12.jpg" alt="Step 12: Settings" width="180"></td>
  </tr>
  <tr>
    <td align="center">Monthly summary, cost charts (clickable bars with details) and consumption charts, vehicle comparison, and forecast.</td>
    <td align="center">Alerts trigger on the chosen date or when less than 1,000 km remain until the next service.</td>
    <td align="center">Quick access to reminders, CSV export and import, the tutorial, and settings.</td>
    <td align="center">Configuration for language, theme, UI scale, accessibility, biometrics, and bug reporting.</td>
  </tr>
</table>
</div>

### 8.2. Key screens (phone)

The full set of screenshots is stored in [Zdjecia_telefon/](README/Zdjecia_diagramy/Zdjecia_telefon/) and [Zdjecia_tablet/](README/Zdjecia_diagramy/Zdjecia_tablet/). Below are the 16 most important phone views, ordered as you use the app.

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">Empty garage</th>
    <th align="center" width="25%">Home (Skoda LPG)</th>
    <th align="center" width="25%">Vehicle selector</th>
    <th align="center" width="25%">1:1 photo cropper</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/02_pusty_garaz.jpg" alt="Empty garage" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/05_start_glowny_skoda_lpg.jpg" alt="Home Skoda LPG" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/06_selektor_pojazdu_rozwiniety.jpg" alt="Vehicle selector" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/08_pojazd_kadrowanie_zdjecia_1x1.jpg" alt="1:1 cropper" width="180"></td>
  </tr>
  <tr>
    <td align="center">Initial screen when no car is saved yet: add manually or import CSV.</td>
    <td align="center">Clickable range card, monthly spending, odometer, and recent entries with consumption.</td>
    <td align="center">The vehicle list expands right under the top bar, with edit and add profile actions.</td>
    <td align="center">Pan and pinch-to-zoom gestures. The rest of the photo stays visible dimmed outside the frame.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">What do you want to add?</th>
    <th align="center" width="25%">Receipt scan (Shell)</th>
    <th align="center" width="25%">Refill after OCR</th>
    <th align="center" width="25%">Expense (Insurance)</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/13_dodaj_arkusz_wyboru.jpg" alt="Add bottom sheet" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/16_tankowanie_skanowanie_paragonu_ocr.jpg" alt="Shell receipt scan" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/18_tankowanie_po_ocr_z_spalaniem.jpg" alt="Refill after OCR" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/21_wydatek_polisa.jpg" alt="Expense Insurance" width="180"></td>
  </tr>
  <tr>
    <td align="center">Two options after tapping the plus button: Refill or Expense.</td>
    <td align="center">A real receipt containing shop items and a PTU tax summary.</td>
    <td align="center">OCR filtered out shop items and tax, and after entering the odometer calculated 3.9 l/100 km.</td>
    <td align="center">Validity defaults to one year minus one day. Quick chips pull days and time from Settings.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">History</th>
    <th align="center" width="25%">Calculator (Phase 1)</th>
    <th align="center" width="25%">Calculator (+100 km)</th>
    <th align="center" width="25%">Trip planner</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/23_historia_wszystkie.jpg" alt="History" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/26_kalkulator_okno_ostatnie.jpg" alt="Calculator Phase 1" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/30_kalkulator_symulacja_plus_100km.jpg" alt="Calculator plus 100 km" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/33_kalkulator_planer_wynik.jpg" alt="Trip planner" width="180"></td>
  </tr>
  <tr>
    <td align="center">Category filters, cost summary, and loading in batches of 30 entries.</td>
    <td align="center">LPG depletes together with warm-up petrol (332 km, 34%).</td>
    <td align="center">After a +100 km simulation, gas runs out and the calculator switches to petrol (184 km).</td>
    <td align="center">Trip cost computed from the vehicle's consumption and fuel price (87.14 PLN for 300 km).</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">Analytics (LPG)</th>
    <th align="center" width="25%">Reminders</th>
    <th align="center" width="25%">More (PL)</th>
    <th align="center" width="25%">Settings and Accessibility</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/35_analizy_koszty_i_spalanie_lpg.jpg" alt="Analytics LPG" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/42_przypomnienia_przebieg_i_data.jpg" alt="Reminders" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/43_wiecej_pl.jpg" alt="More PL" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/57_ustawienia_dostepnosc_wlaczona.jpg" alt="Settings and Accessibility" width="180"></td>
  </tr>
  <tr>
    <td align="center">Costs over time and average consumption calculated separately for the selected fuel.</td>
    <td align="center">Separate section for odometer alerts (<= 1,000 km) and date-with-time reminders.</td>
    <td align="center">CSV export/import, tutorial, bug report, and privacy policy.</td>
    <td align="center">6 accessibility options, including high contrast, bold text, and 56 dp touch fields.</td>
  </tr>
</table>
</div>

Below are newer screenshots showing the updated History tab, the shared MD3 date picker, clickable month details in Analytics, and Android notification settings.

<div align="center">
<table>
  <tr>
    <th align="center" width="25%">Redesigned vehicle selector</th>
    <th align="center" width="25%">History filters</th>
    <th align="center" width="25%">Custom date range</th>
    <th align="center" width="25%">All vehicles with filters</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/59_historia_selektor_pojazdu_wszystkie.jpg" alt="Redesigned MD3 vehicle selector" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/60_historia_filtry_arkusz.jpg" alt="History filters bottom sheet" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/62_historia_filtry_wlasny_zakres.jpg" alt="History filters with custom date range" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/63_historia_wszystkie_pojazdy_filtry_aktywne.jpg" alt="History for all vehicles with active filters" width="180"></td>
  </tr>
  <tr>
    <td align="center">Highlighted All vehicles row (4 in garage) inside a detached rounded panel.</td>
    <td align="center">Sorting and date range without duplicating vehicle selection from the top bar.</td>
    <td align="center">After picking a custom range, the selected dates stay visible before applying.</td>
    <td align="center">Active filters and dates inside the summary card, with vehicle badges on entries.</td>
  </tr>
</table>
</div>

<div align="center">
<table>
  <tr>
    <th align="center" width="33%">MD3 date range picker</th>
    <th align="center" width="33%">Month details (Analytics)</th>
    <th align="center" width="33%">Notification permissions</th>
  </tr>
  <tr>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/61_kalendarz_zakres_dat_md3.jpg" alt="MD3 date range picker" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/64_analizy_szczegoly_miesiaca_arkusz.jpg" alt="Analytics month details sheet" width="180"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/65_android_powiadomienia_systemowe_wlaczone.jpg" alt="Android system notification settings" width="180"></td>
  </tr>
  <tr>
    <td align="center">Shared dialog with a single-line `From - To` header used in History and Analytics.</td>
    <td align="center">Bottom sheet opened from a month bar: consumption, categories, and jump to History by highest cost.</td>
    <td align="center">Android system screen opened by the periodic permission reminder.</td>
  </tr>
</table>
</div>

### 8.3. Phone vs Tablet (adaptive MD3 layout)

Starting at `600 dp` width, the bottom bar turns into a side `NavigationRail`, and in landscape (`Expanded`) screens split into two columns. In History and More, tapping an item opens the detail pane immediately beside the list.

<div align="center">
<table>
  <tr>
    <th align="center">Screen</th>
    <th align="center">Phone (1 column)</th>
    <th align="center">Tablet landscape (2 columns / Master-Detail)</th>
  </tr>
  <tr>
    <td align="center"><strong>Home</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/05_start_glowny_skoda_lpg.jpg" alt="Home phone" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/01_tablet_poziom_start_selektor_pojazdow.jpg" alt="Home tablet landscape" width="460"></td>
  </tr>
  <tr>
    <td align="center"><strong>History</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/23_historia_wszystkie.jpg" alt="History phone" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/03_tablet_poziom_historia_master_detail.jpg" alt="History tablet Master-Detail" width="460"></td>
  </tr>
  <tr>
    <td align="center"><strong>Analytics</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/35_analizy_koszty_i_spalanie_lpg.jpg" alt="Analytics phone" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/05_tablet_poziom_analizy_pojazd.jpg" alt="Analytics tablet landscape" width="460"></td>
  </tr>
  <tr>
    <td align="center"><strong>Month details</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/64_analizy_szczegoly_miesiaca_arkusz.jpg" alt="Month details phone" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/13_tablet_poziom_analizy_szczegoly_miesiaca.jpg" alt="Month details tablet dialog" width="460"></td>
  </tr>
  <tr>
    <td align="center"><strong>More and Reminders</strong></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_telefon/42_przypomnienia_przebieg_i_data.jpg" alt="Reminders phone" width="200"></td>
    <td align="center"><img src="README/Zdjecia_diagramy/Zdjecia_tablet/09_tablet_poziom_wiecej_przypomnienia.jpg" alt="More and Reminders tablet" width="460"></td>
  </tr>
</table>
</div>

---

## 9. Testing and project setup guide

This section covers two paths: installing the ready-made app on a phone, and running, building, and testing the project from source on a clean computer.

### 9.1. Running the app (for users)

If you only want to test or use the app on a phone running **Android 13.0 (API 33)** or newer:

1. Download the latest signed Release APK: **[Download app-release.apk](https://github.com/Deskalisko/PUM/releases/latest/download/app-release.apk)** (all releases: [GitHub Releases](https://github.com/Deskalisko/PUM/releases/)).
1. Open the downloaded `.apk` file on your device and allow installation from your browser or file manager.
   - _Note for Huawei devices:_ when installing outside AppGallery, the system may display a security warning about no store verification. You can bypass it using the install button.
1. On first launch, the **13-step tutorial ("Guide")** starts and walks through the main screens plus the home-screen widget and app shortcuts. Once you have added a vehicle, you can replay it anytime under **More → Guide**.
1. MotoLog is built for tracking your own vehicles. On the empty start screen, tap **Add vehicle** to start fresh. If you want to test charts and history with sample data first, download **[motolog_demo_flota.csv](https://github.com/Deskalisko/PUM/releases/latest/download/motolog_demo_flota.csv)** (377 entries from 2024 to 2026 across 4 vehicles: Toyota RAV4 PHEV, Skoda Octavia LPG+PB95, Volkswagen Golf TDI, and Yamaha MT-07) and tap **Import history (CSV)** on the start screen or later **More → Import from CSV**. Import merges new vehicles and entries without erasing existing ones.

### 9.2. Running and building the project (for developers)

#### Required tools and versions

| Technology / Tool               | Version                                             | Description and link                                                                                                                |
| :------------------------------ | :-------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------- |
| **Android Studio**              | Supporting AGP 9.5+                                 | Official IDE for builds, emulator, and Compose previews. [Download Android Studio](https://developer.android.com/studio)            |
| **JDK**                         | 17–24                                               | Required to run Gradle (bytecode target is Java 11). Android Studio includes a bundled JBR.                                         |
| **Android SDK**                 | `compileSdk` / `targetSdk` **37** (`minSdk` **33**) | Installed via _SDK Manager_ inside Android Studio.                                                                                  |
| **Gradle (Wrapper)**            | **9.9.1**                                           | Included in the repository (`gradlew` / `gradlew.bat`); no separate installation needed.                                            |
| **AGP / Kotlin / KSP**          | **9.5.1** / **2.2.10** / **2.2.10-2.0.2**           | Downloaded automatically during project sync (`MotoLog/gradle/libs.versions.toml`).                                                 |
| **Room / Compose BOM / ML Kit / Glance** | **2.7.0** / **2026.02.01** / **16.0.1** / **1.3.0-alpha02** | Main dependencies fetched from Maven Central / Google Maven.                                                                        |
| **Python 3** _(optional)_       | 3.10+                                               | Only needed to run the OCR receipt generator and tests in `README/ocr_testy/`. [Download Python](https://www.python.org/downloads/) |

#### Step-by-step environment setup

1. **Get the source code:** clone the repository or extract the project archive:
   ```powershell
   git clone https://github.com/Deskalisko/PUM.git
   cd PUM\MotoLog
   ```
2. **Open in Android Studio:** select **File → Open** and choose the `MotoLog` directory (the one containing `settings.gradle.kts` and `gradlew.bat`).
3. **Download SDK and sync:** on first open, Android Studio creates `local.properties` with your local Android SDK path and runs _Gradle Sync_. If sync reports missing **SDK Platform 37**, install it under **Tools → SDK Manager → SDK Platforms**.
4. **Run on a phone or emulator:**
   - In Android Studio, pick an emulator running **Android 13+ (API 33+)** or connect a physical device with USB debugging enabled and click **Run**.
   - From the command line:
     ```powershell
     cd MotoLog
     .\gradlew.bat assembleDebug
     # or install directly onto a connected phone / emulator:
     .\gradlew.bat installDebug
     ```
5. **Run the tests:**

   ```powershell
   # JVM unit tests and Compose views in Robolectric 4.16:
   .\gradlew.bat testDebugUnitTest

   # Instrumented tests (requires a running emulator or physical device):
   .\gradlew.bat connectedDebugAndroidTest

   # Optional Python OCR parser tests:
   cd ..\README\ocr_testy
   python generuj_zestaw_paragonow.py --count 600 --seed 123
   python test_receipt_parser.py
   ```

   The JVM test suite includes `RecurrenceScheduleTest` (including `activeForForecastKeepsSeparateSeriesWithSameTotal`), `HistoryFilterTest`, `AnalyticsMonthBreakdownTest`, `PermissionCheckPolicyTest`, `MotoLogWidgetStateTest`, and Compose + Robolectric tests in `HistoryAndAnalyticsDrillDownTest`.

6. **Build a signed Release (optional):** `MotoLog/keystore.properties` is not tracked in the repository. For your own production build, add a local `keystore.properties` (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`) or use the standard `assembleDebug` variant.

#### Common issues on a fresh setup

- **`SDK location not found` error:** open the project in Android Studio so it generates `MotoLog/local.properties`, or create it manually with `sdk.dir=C:\\Users\\<name>\\AppData\\Local\\Android\\Sdk` (on Linux/macOS, use the appropriate SDK directory path).
- **Out of memory or Gradle hang on first import:** make sure you use the JDK (17–24) bundled with Android Studio and have internet access for the initial download of dependencies and the `mlkit:text-recognition` model.
- **Screen too narrow message:** the minimum supported window width is `320 dp`. On an emulator with a smaller resolution, select a standard phone profile.
- **No test data on a clean install:** sample CSV files are available at [motolog_demo_flota.csv](https://github.com/Deskalisko/PUM/releases/latest/download/motolog_demo_flota.csv) and `MotoLog/app/src/test/resources/motolog_sample.csv`.

---

## 10. Summary

This project delivered a working MotoLog Android app along with documentation covering its actual architecture, Room (v3) database, core mechanisms (two-phase range, offline receipt OCR, CSV exchange, and reminders), and Material Design 3 interface. The analytical sections (requirements `WF-01`–`WF-17`, `WNF-01`–`WNF-06`, rules `RB-01`–`RB-07`, and UML diagrams) were carried over from the design phase and adjusted to match how the app actually works.

### 10.1. Key design decisions

- **Native Android and MVVM pattern:** choosing Kotlin and Jetpack Compose with Material Design 3 simplifies working with system alarms and files, and splitting the code into layers with a lightweight dependency container (`AppContainer`) avoids heavy frameworks for a single-app scope.
- **Relational SQLite schema and Room (v3):** separating fuel sources into their own table, splitting expense subtypes into 1:1 relations, and storing monetary amounts as integers in minor units (`Long`/`INTEGER`) eliminate empty columns and rounding errors.
- **No custom backend required:** the database, bundled OCR module (ML Kit), notifications (`AlarmManager`), and CSV data exchange (41 columns) via Storage Access Framework all run locally on the device without user accounts.

### 10.2. Limitations, problems solved, and next steps

The local-first model means data saved on one phone does not sync automatically across devices belonging to household members or co-owners; moving it requires exporting and importing a CSV file. On-device bundled OCR increases the APK size and may require manual field corrections on badly crumpled or faded receipts. Odometer-based reminders also depend on the driver keeping the mileage reading up to date.

**Problems solved during development:**

- handling multi-fuel and crumpled receipts (geometric row reconstruction by coordinates and testing on 600 samples in Python before porting to Kotlin),
- adapting notifications to Android 13+ and Google Play rules (dropping `SCHEDULE_EXACT_ALARM` and requesting permission only when configuring alerts),
- two-phase range calculation for PHEV hybrids and LPG vehicles,
- atomic CSV import inside a single Room transaction,
- reducing APK size by migrating icons to Material Symbols.

### 10.3. Post-project evolution

The final version submitted for the university course is release **`v1.0.2`** (Android 12+, API 31). The UML diagrams in Chapter 3 and the schemas in Chapter 5 (`Projekt_PUM_MotoLog.simp`) stay frozen as a snapshot of that release. All later versions (**`v1.0.3`** and newer) are personal development for my own use, without redrawing those diagrams or changing the Room v3 database schema (`dbdiagram.txt` stays up to date).

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Code</th>
      <th align="left">Type of change</th>
      <th align="left">Description</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><code>UC-P1</code> / <code>WF-P1</code></td>
      <td>Modified (<code>UC07</code>, <code>WF-06</code>)</td>
      <td>History with 7 category filters (added <em>Leasing</em> and <em>Other</em>), a minimalist sheet for sorting (4 modes) and date ranges (<code>MotoLogDateRangeDialog</code>), vehicle badges on entries, and an active filter summary inside the <em>VISIBLE ENTRIES</em> card. The expanded selector collapses before the filter sheet opens.</td>
    </tr>
    <tr>
      <td><code>UC-P2</code> / <code>WF-P2</code></td>
      <td>New (extends <code>UC09</code>, <code>WF-09</code>)</td>
      <td>Clickable month and day bars in the Analytics <em>Costs over time</em> chart. They open an adaptive detail view (~88% bottom sheet on phone, centered dialog on tablet) with total cost, fuel consumption per source, and vehicle/category breakdowns. Tapping a category or vehicle jumps to History sorted by highest cost (<code>COST_DESC</code>).</td>
    </tr>
    <tr>
      <td><code>UC-P3</code> / <code>WF-P3</code></td>
      <td>New (extends <code>UC18</code>, <code>WF-17</code>)</td>
      <td>Periodic check for missing permissions (<code>PermissionCheckDialog</code>) every 30 days or 300 launches explaining what the permission does, linking to system settings, and offering a <em>Don't show again</em> option.</td>
    </tr>
    <tr>
      <td><code>UC-P4</code> / <code>WF-P4</code></td>
      <td>New (personal release <code>v1.0.4+</code>)</td>
      <td>4×1 home-screen widget (Jetpack Glance <code>1.3.0-alpha02</code>, resizable down to <code>180 dp</code>) with vertical scrolling across vehicle cards (native snap-scrolling on Android 17), live estimated range, and <em>+ Refuel</em> / <em>+ Expense</em> buttons. The new 13th tutorial step covers the widget and shortcuts.</td>
    </tr>
    <tr>
      <td><code>UC-P5</code> / <code>WF-P5</code></td>
      <td>New (personal release <code>v1.0.4+</code>)</td>
      <td>App Shortcuts on long-press of the MotoLog icon (<em>+ Refuel</em>, <em>Scan receipt</em> with automatic OCR camera launch, and <em>+ Expense</em>) using custom icons matching the app palette. With multiple vehicles, they open a minimal <em>Select vehicle</em> dialog (no Cancel/Continue buttons: tapping a vehicle opens the form directly).</td>
    </tr>
    <tr>
      <td><code>RB-P1</code></td>
      <td>New rule</td>
      <td>The permission reminder never shows on first launch, during the guided tutorial, or when all required permissions are already granted.</td>
    </tr>
    <tr>
      <td><code>RB-P2</code></td>
      <td>Forecast fix</td>
      <td>In <code>RecurrenceSchedule.activeForForecast</code>, leasing installment series are grouped by vehicle, installment count, and normalized expense name so two separate contracts with the same number of installments stay in the forecast.</td>
    </tr>
    <tr>
      <td><code>RB-P3</code></td>
      <td>New rule (personal release <code>v1.0.4+</code>)</td>
      <td>Vehicles in the selector (throughout the app and on the widget) are always ordered by most recently used (MRU, DataStore key <code>recent_vehicle_ids</code>). The selector is one unified MD3 card without repeating the active vehicle in the list below; after tapping another car, it collapses smoothly first and only then promotes the selection to the top.</td>
    </tr>
    <tr>
      <td><code>WNF-P1</code></td>
      <td>Requirement change (personal release <code>v1.0.4+</code>)</td>
      <td>Minimum Android version bumped from Android 12 (API 31) to <strong>Android 13 (API 33)</strong> for native monochrome icons and consistent notification permissions. Added a new adaptive app icon (range gauge mark, monochrome layer, and splash logo) with <code>512×512</code> sources in <code>MotoLog/assets/icon/</code>.</td>
    </tr>
    <tr>
      <td><code>UC-P6</code> / <code>WF-P6</code></td>
      <td>New (personal release <code>v1.0.5+</code>)</td>
      <td>30-day manual CSV backup reminder (when data exists and auto-backup is off, with <em>Don't show again</em> and a toggle in Settings) plus optional automatic CSV backup via SAF (pick folder once, 7/14/30/60-day interval, keep 1–10 copies). On app launch it saves a consistent Room snapshot under a brief UI lock and removes oldest managed files only after the new file finishes writing. Backs up the full Room database (excluding photos on disk and <code>DataStore</code> preferences).</td>
    </tr>
    <tr>
      <td><code>UC-P7</code> / <code>WF-P7</code></td>
      <td>Modified (personal release <code>v1.0.5+</code>)</td>
      <td>Renamed the <em>More</em> tab to <strong><em>Settings</em></strong> and reorganized it into 5 single-level categories (<em>Appearance &amp; language</em>, <em>Notifications</em>, <em>Data &amp; CSV backup</em>, <em>Accessibility</em>, <em>Help &amp; about</em>) modeled after Android Settings (two-pane master–detail on tablets). <em>Reminders</em> merged into <em>Notifications</em> as a collapsible list split by mileage and date.</td>
    </tr>
    <tr>
      <td><code>UC-P8</code> / <code>WF-P8</code></td>
      <td>New (personal release <code>v1.0.5+</code>)</td>
      <td>Clickable consumption bars in Analytics. They open details for the full-to-full segment (distance, amount, cost, fuel-only cost/km, and clickable refueling entries for editing). On multi-fuel vehicles, other sources appear separately and only when refueled strictly inside the same odometer range.</td>
    </tr>
  </tbody>
</table>
</div>

Planned for later: **OCR for expenses** (workshop invoices, insurance receipts) and a separate **full-vehicle cost per km (TCO)** covering service, insurance, and fees.

The tutorial now has **14 steps** (step 10 previews both clickable charts, step 14 previews the widget and shortcuts, and the step 1→2 transition no longer jumps). UI labels were unified from <em>fuel burn</em> to universal <em>consumption</em> across fuels and electric, the History filter sheet now slides down smoothly when closed, and vertical photo panning in the crop dialog is fixed.

---

## 11. Project prompts and privacy

### 11.1. Additional materials and prompts

- **Project prompts:** selected key prompts used while building the app, database schema, OCR tests, adaptive layout, and post-project updates are available in **[README/prompt.txt](README/prompt.txt)** (<a href="README/prompt.txt" target="_blank">open prompt.txt in a new tab</a>). The full history of every conversation is missing because I started logging them partway through development, so this file only contains what could be reconstructed and recorded along the way.
- **Database schema (DBML):** the full definition of all 11 Room v3 tables with keys and indexes is available in **[README/dbdiagram.txt](README/dbdiagram.txt)**.
- **UML and mockup project (Software Ideas Modeler):** all diagrams and mockups in both Polish and English (`*_en`) versions are included in **[README/Projekt_PUM_MotoLog.simp](README/Projekt_PUM_MotoLog.simp)**.
- **OCR test dataset (Python):** scripts generating 600 receipts and accuracy tests are in **[README/ocr_testy/](README/ocr_testy/)**.
- **Initial MD3 sketches:** hand-drawn screens for phones and tablets are available in **[README/Zdjecia_diagramy/Dominik Kuraś.pdf](README/Zdjecia_diagramy/Dominik%20Kura%C5%9B.pdf)**.

### 11.2. AI models used

Both the app and documentation were built with help from several language models. Once the orchestrator became available, Gemini Neon led coordination while smaller models handled specific implementation or audit work.

<div align="center">
<table>
  <thead>
    <tr>
      <th align="left">Model</th>
      <th align="left">Approximate share</th>
      <th align="left">Role</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><strong>Gemini Neon (Orchestrator)</strong></td>
      <td>Main coordinator</td>
      <td>Planning, delegating tasks, and managing smaller models (briefly including DeepSeek 4.1 Flash).</td>
    </tr>
    <tr>
      <td><strong>Gemini Hydrogen</strong></td>
      <td>~30%</td>
      <td>A large portion of app implementation.</td>
    </tr>
    <tr>
      <td><strong>Gemini Helium</strong></td>
      <td>Latest fixes</td>
      <td>Most of the recent and quick fixes.</td>
    </tr>
    <tr>
      <td><strong>DeepSeek 4.1 Flash / Pro</strong></td>
      <td>~10-20%</td>
      <td>Planning, testing, and audits (4.1 Flash was also briefly coordinated by Neon).</td>
    </tr>
  </tbody>
</table>
</div>

Gemini Carbon, Gemini Argon, Anthropic models, and OpenAI models were not used.

### 11.3. Privacy and your data

- Your entire history of vehicles, refills, expenses, reminders, and photos stays locally on the device (`android:allowBackup="false"`, exclusions in `backup_rules.xml` and `data_extraction_rules.xml`).
- The app requires no account, contains no ads or analytics trackers, and the OCR model (ML Kit v2) runs offline.
- The only optional network connection handles manual bug reports from **More → Report an issue** (description and up to 2 screenshots selected by the user in _Photo Picker_, sent via a Cloudflare Worker to GitHub Issues).
- Full document: **[MotoLog Privacy Policy](https://deskalisko.github.io/PUM/privacy-policy.html)**.
