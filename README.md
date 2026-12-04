
# SplitMate – Bill Splitting Application

## 1. Project Overview

SplitMate is an Android mobile application developed to help users divide group expenses easily and accurately. It allows users to calculate equal or custom bill amounts, save bill records, view previous transactions and share bill breakdowns.

This application was developed as part of the ICT602 Mobile Technology and Development Individual Assignment.

## 2. Problem Statement

When sharing expenses with friends or groups, calculating individual payments manually can be inconvenient and may lead to calculation errors.

SplitMate provides a simple solution by allowing users to calculate and manage shared expenses through a mobile application.

## 3. Objectives

- To simplify the process of splitting group expenses.
- To provide accurate equal and custom bill calculations.
- To allow users to save and retrieve previous bill records.
- To provide a sharing function for bill breakdowns.

## 4. Application Features

### Equal Split
Divides the total bill amount equally among all participants.

### Custom Split
Allows users to assign different amounts to individual participants.

### Save Bills
Stores bill records for future reference.

### Bill History
Displays previously saved bills.

### Delete Bills
Allows users to remove unwanted saved bill records.

### Share Bill
Allows users to share bill breakdowns using Android Share Intent.

## 5. Application Screenshots

### Home Screen
![Home Screen](home.jpg)

### Create Bill Screen
![Create Bill](create-bill.jpg)

### Calculation Result
![Calculation Result](calculation-result.jpg)

### Bill History
![Bill History](bill-history.jpg)

### About Screen
![About Screen](about.jpg)

## 6. Technologies Used

- Android Studio
- Kotlin
- XML
- SharedPreferences
- Android Intent

## 7. Installation Guide

1. Download or clone the SplitMate repository from GitHub.
2. Open Android Studio.
3. Select Open and choose the downloaded SplitMate project folder.
4. Wait for Gradle Sync to complete.
5. Connect an Android device or start an emulator.
6. Click Run to launch the application.

## 8. How to Use

1. Open the SplitMate application.
2. Select Create New Bill.
3. Enter the bill title and total amount.
4. Enter the number of participants.
5. Choose Equal Split or Custom Split.
6. Calculate the bill.
7. Save the bill if you want to keep the record.
8. Open History to view previously saved bills.
9. Use the Share function to share the bill breakdown.

## 9. Data Storage

SplitMate uses SharedPreferences to store saved bill records locally on the device. Users can retrieve and manage their saved bills through the History screen.

## 10. Testing

The application is tested using normal, boundary and invalid input scenarios to evaluate its calculation functions, data storage, validation and sharing features.

A detailed testing table containing test inputs, expected outputs, actual outputs and test status is provided in the project testing documentation.

## 11. Limitations

- Bill records are stored locally on the device.
- The application does not provide cloud synchronisation.
- The application does not support online bill payments.
- The application is designed for simple group expense splitting.

## 12. Developer Information

- **Name:** Razween Amalin Binti Ahmad Azwari
- **Student ID:** 2025477764
- **Programme:** Bachelor of Computer Science (Mobile Computing) with Honours
- **Course:** ICT602 Mobile Technology and Development

## 13. GitHub Repository

[SplitMate GitHub Repository](https://github.com/razweenamalin/SplitMate)

## 14. Copyright

© 2026 SplitMate. All rights reserved.

