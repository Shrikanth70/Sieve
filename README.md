# Sieve
> Dump your thoughts. Get your next move.

## Overview

Sieve is an AI-powered cognitive decluttering application that transforms mental clutter into clear actions, decisions, and thoughts. Users can quickly perform a brain dump and receive structured insights powered by Gemini AI.

## Features

* **Brain Dump Input**: A single text canvas to write all thoughts, tasks, and feelings.
* **AI-Powered Analysis**: Sifts through unstructured dumps using modern generative AI.
* **Action Extraction**: Converts worries and tasks into clear, actionable checklists.
* **Decision Recommendations**: Outlines options and reasons for undecided choices.
* **Thought Organization**: Groups reflections and concerns with chips for mental clarity.
* **Local-First Storage**: Keeps all history secure and private on your device.
* **Secure API Key Storage**: Preferences are saved locally using Jetpack DataStore.
* **History Tracking**: Review previous decluttering sessions anytime.

## Tech Stack

* **Language**: Kotlin
* **UI Framework**: Jetpack Compose (Material 3)
* **Architecture**: MVVM (Model-View-ViewModel) + Clean Architecture
* **Dependency Injection**: Dagger Hilt
* **Local Database**: Room (SQLite)
* **Preference Storage**: Preferences DataStore
* **AI Integration**: Google Generative AI Android SDK (Gemini API)
* **Asynchronous Logic**: Coroutines & StateFlow

## Privacy

* All user data remains local and on-device.
* Users provide their own Gemini API key.
* No middleman backend services are used.

## Status

Currently under active development.
