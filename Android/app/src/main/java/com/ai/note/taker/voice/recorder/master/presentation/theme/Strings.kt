package com.ai.note.taker.voice.recorder.master.presentation.theme

import androidx.compose.runtime.Composable
import com.ai.note.taker.voice.recorder.master.R

/**
 * String resource helpers for Compose
 * Usage: Strings.hello, Strings.welcome, etc.
 */
object Strings {
    // Login Screen
    val hello: Int @Composable get() = R.string.hello
    val welcome: Int @Composable get() = R.string.welcome
    val email: Int @Composable get() = R.string.email
    val password: Int @Composable get() = R.string.password
    val emailPlaceholder: Int @Composable get() = R.string.email_placeholder
    val logIn: Int @Composable get() = R.string.log_in
    val dontHaveAccount: Int @Composable get() = R.string.dont_have_account
    val signUp: Int @Composable get() = R.string.sign_up

    // Register Screen
    val newAccount: Int @Composable get() = R.string.new_account
    val fullName: Int @Composable get() = R.string.full_name
    val mobileNumber: Int @Composable get() = R.string.mobile_number
    val dateOfBirth: Int @Composable get() = R.string.date_of_birth
    val alreadyHaveAccount: Int @Composable get() = R.string.already_have_account
    val logInText: Int @Composable get() = R.string.log_in_text

    // Home Screen
    val home: Int @Composable get() = R.string.home
    val searchMeetings: Int @Composable get() = R.string.search_meetings
    val recentMeetings: Int @Composable get() = R.string.recent_meetings
    val noMeetingsFound: Int @Composable get() = R.string.no_meetings_found
    val allMeetings: Int @Composable get() = R.string.all_meetings

    // Record Audio Screen
    val newRecording: Int @Composable get() = R.string.new_recording
    val liveDraftTranscript: Int @Composable get() = R.string.live_draft_transcript
    val analyzingRecording: Int @Composable get() = R.string.analyzing_recording
    val recordingAnalyzed: Int @Composable get() = R.string.recording_analyzed

    // Meeting Detail Screen
    val summary: Int @Composable get() = R.string.summary
    val transcript: Int @Composable get() = R.string.transcript
    val details: Int @Composable get() = R.string.details
    val rateSummaryQuality: Int @Composable get() = R.string.rate_summary_quality

    // Settings Screen
    val settings: Int @Composable get() = R.string.settings
    val calendar: Int @Composable get() = R.string.calendar
    val connectCalendar: Int @Composable get() = R.string.connect_calendar
    val botConfiguration: Int @Composable get() = R.string.bot_configuration
    val recordings: Int @Composable get() = R.string.recordings
    val trash: Int @Composable get() = R.string.trash
    val notification: Int @Composable get() = R.string.notification
    val support: Int @Composable get() = R.string.support
    val giveFeedback: Int @Composable get() = R.string.give_feedback
    val rateApp: Int @Composable get() = R.string.rate_app
    val shareApp: Int @Composable get() = R.string.share_app
    val appVersion: Int @Composable get() = R.string.app_version
    val legal: Int @Composable get() = R.string.legal
    val privacyPolicy: Int @Composable get() = R.string.privacy_policy
    val termsOfService: Int @Composable get() = R.string.terms_of_service
    val logOut: Int @Composable get() = R.string.log_out

    // Bottom Sheet
    val recordAudio: Int @Composable get() = R.string.record_audio
    val uploadAudio: Int @Composable get() = R.string.upload_audio
    val addBotToLiveMeeting: Int @Composable get() = R.string.add_bot_to_live_meeting
}

