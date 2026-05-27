package com.example.ui.models

data class AppService(
    val id: String,
    val name: String,
    val url: String,
    val category: String,
    val description: String,
    val iconName: String, // String representation to map to material icons
    val isGoogle: Boolean = true
) {
    companion object {
        val SERVICES = listOf(
            AppService("google_search", "Google Search", "https://www.google.com", "Search & AI", "Search the web with the world's most popular search engine.", "search"),
            AppService("gemini", "Google Gemini", "https://gemini.google.com", "Search & AI", "Interact with Google's conversational AI assistant.", "psychology"),
            AppService("youtube", "YouTube", "https://m.youtube.com", "Media & Entertainment", "Watch, upload, and share video content with ease.", "play_circle"),
            AppService("gmail", "Gmail", "https://mail.google.com", "Productivity & Communication", "Access secure, intuitive email service directly.", "mail"),
            AppService("maps", "Google Maps", "https://maps.google.com", "Media & Entertainment", "Real-time navigation, maps, and local search.", "map"),
            AppService("drive", "Google Drive", "https://drive.google.com", "Productivity & Communication", "Cloud file repository, storage, and file sharing solution.", "cloud"),
            AppService("docs", "Google Docs", "https://docs.google.com", "Office Suite", "Collaborative online word processing platform.", "description"),
            AppService("sheets", "Google Sheets", "https://sheets.google.com", "Office Suite", "Intelligent spreadsheets and data analysis charts.", "table_chart"),
            AppService("slides", "Google Slides", "https://slides.google.com", "Office Suite", "Interactive slides and presentation designer.", "co_present"),
            AppService("photos", "Google Photos", "https://photos.google.com", "Media & Entertainment", "Automatic sync, organization, and visual searching of photos.", "image"),
            AppService("calendar", "Google Calendar", "https://calendar.google.com", "Productivity & Communication", "Manage schedule, set up meetings, and track tasks.", "calendar_month"),
            AppService("translate", "Google Translate", "https://translate.google.com", "Search & AI", "Translate phrases, text documents, and language inputs.", "g_translate"),
            AppService("keep", "Google Keep", "https://keep.google.com", "Productivity & Communication", "Organize thoughts, pin lists, and save mental notes.", "edit_note"),
            AppService("meet", "Google Meet", "https://meet.google.com", "Productivity & Communication", "High-quality cloud video communications and web meetings.", "video_call"),
            AppService("classroom", "Google Classroom", "https://classroom.google.com", "Workspace & Education", "Streamline schoolwork, coordinate learning resources, and assignments.", "school")
        )

        val CATEGORIES = SERVICES.map { it.category }.distinct()
    }
}
