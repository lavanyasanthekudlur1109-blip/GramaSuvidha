package com.mindmatrix.gramasuvidha

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private var language = AppLanguage.English
    private lateinit var projects: List<VillageProject>
    private val ratings = mutableMapOf<String, Int>()
    private val sessionPrefs by lazy { getSharedPreferences("grama_suvidha_session", Context.MODE_PRIVATE) }
    private var currentUserName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projects = ProjectRepository(this).loadProjects()
        language = if (sessionPrefs.getString(KEY_LANGUAGE, "en") == "kn") AppLanguage.Kannada else AppLanguage.English
        currentUserName = sessionPrefs.getString(KEY_USER_NAME, "").orEmpty()
        showSplashScreen()
    }

    private fun showSplashScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 36, 36, 36)
            setBackgroundColor(0xFFF7F8F2.toInt())
            layoutParams = ViewGroup.LayoutParams(match, match)
        }
        root.addView(logoMark())
        root.addView(TextView(this).apply {
            text = "Grama-Suvidha"
            textSize = 34f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF2F5F4F.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 6)
        })
        root.addView(TextView(this).apply {
            text = "Digital Notice Board"
            textSize = 16f
            setTextColor(0xFFD36B35.toInt())
            gravity = Gravity.CENTER
        })
        root.addView(ProgressBar(this).apply {
            isIndeterminate = true
            layoutParams = LinearLayout.LayoutParams(wrap, wrap).apply { setMargins(0, 26, 0, 0) }
        })
        setContentView(root)

        Handler(Looper.getMainLooper()).postDelayed({
            openStartScreen()
        }, SPLASH_DELAY_MS)
    }

    private fun openStartScreen() {
        if (currentUserName.isBlank()) {
            showLoginScreen()
        } else {
            showHomeScreen()
        }
    }

    private fun showLoginScreen() {
        val root = verticalRoot().apply {
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(title("Grama-Suvidha"))
        root.addView(subtitle(label("Citizen Login", "ನಾಗರಿಕ ಲಾಗಿನ್")))
        root.addView(languageButtons { showLoginScreen() })
        root.addView(body(label(
            "Sign in to view Panchayat projects, progress updates, feedback, and issue reporting.",
            "ಪಂಚಾಯತ್ ಯೋಜನೆಗಳು, ಪ್ರಗತಿ ನವೀಕರಣಗಳು, ಪ್ರತಿಕ್ರಿಯೆ ಮತ್ತು ಸಮಸ್ಯೆ ವರದಿ ನೋಡಲು ಲಾಗಿನ್ ಮಾಡಿ."
        )))

        val phoneInput = loginInput(label("Mobile number", "ಮೊಬೈಲ್ ಸಂಖ್ಯೆ"), InputType.TYPE_CLASS_PHONE)
        val nameInput = loginInput(label("Full name", "ಪೂರ್ಣ ಹೆಸರು"), InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
        val wardInput = loginInput(label("Ward / village", "ವಾರ್ಡ್ / ಗ್ರಾಮ"), InputType.TYPE_CLASS_TEXT)

        root.addView(phoneInput)
        root.addView(nameInput)
        root.addView(wardInput)
        root.addView(Button(this).apply {
            text = label("Login", "ಲಾಗಿನ್")
            layoutParams = LinearLayout.LayoutParams(match, wrap)
            setOnClickListener {
                val phone = phoneInput.text.toString().trim()
                val name = nameInput.text.toString().trim()
                val ward = wardInput.text.toString().trim()
                if (phone.length < 10 || name.isBlank() || ward.isBlank()) {
                    Toast.makeText(
                        this@MainActivity,
                        label("Enter valid mobile number, name, and ward.", "ಸರಿಯಾದ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ, ಹೆಸರು ಮತ್ತು ವಾರ್ಡ್ ನಮೂದಿಸಿ."),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                currentUserName = name
                sessionPrefs.edit()
                    .putString(KEY_USER_NAME, name)
                    .putString(KEY_USER_PHONE, phone)
                    .putString(KEY_USER_WARD, ward)
                    .apply()
                showHomeScreen()
            }
        })
        root.addView(TextView(this).apply {
            text = label("Demo login: no password or internet required.", "ಡೆಮೊ ಲಾಗಿನ್: ಪಾಸ್‌ವರ್ಡ್ ಅಥವಾ ಇಂಟರ್ನೆಟ್ ಅಗತ್ಯವಿಲ್ಲ.")
            textSize = 13f
            setTextColor(0xFF667066.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 0)
        })

        setContentView(scroll(root))
    }

    private fun showHomeScreen() {
        val root = verticalRoot()
        root.addView(title("Grama-Suvidha"))
        root.addView(subtitle(label("Citizen Dashboard", "ನಾಗರಿಕ ಡ್ಯಾಶ್‌ಬೋರ್ಡ್")))
        if (currentUserName.isNotBlank()) {
            root.addView(dashboardWelcomeCard())
        }
        root.addView(languageButtons { showHomeScreen() })
        root.addView(body(label(
            "Choose what you want to do. Reporting issues, viewing projects, and checking submitted reports are now separate screens.",
            "ನೀವು ಮಾಡಲು ಬಯಸುವುದನ್ನು ಆಯ್ಕೆ ಮಾಡಿ. ಸಮಸ್ಯೆ ವರದಿ, ಯೋಜನೆ ವೀಕ್ಷಣೆ ಮತ್ತು ಸಲ್ಲಿಸಿದ ವರದಿಗಳ ಪರಿಶೀಲನೆ ಈಗ ಪ್ರತ್ಯೇಕ ಪರದೆಗಳಲ್ಲಿವೆ."
        )))
        root.addView(menuButton(label("View Projects", "ಯೋಜನೆಗಳನ್ನು ನೋಡಿ"), 0xFF2F5F4F.toInt()) { showProjectList() })
        root.addView(menuButton(label("Report an Issue", "ಸಮಸ್ಯೆ ವರದಿ ಮಾಡಿ"), 0xFFD36B35.toInt()) { showReportIssueScreen() })
        root.addView(menuButton(label("Citizen Feedback", "ನಾಗರಿಕ ಪ್ರತಿಕ್ರಿಯೆ"), 0xFF4A5D7A.toInt()) { showFeedbackScreen() })
        root.addView(menuButton(label("Language Selection", "ಭಾಷೆ ಆಯ್ಕೆ"), 0xFF7A4E8A.toInt()) { showLanguageSelectionScreen() })
        root.addView(menuButton(label("Offline Cached Projects", "ಆಫ್‌ಲೈನ್ ಉಳಿಸಿದ ಯೋಜನೆಗಳು"), 0xFF2D7D8A.toInt()) { showOfflineProjectsScreen() })
        root.addView(menuButton(label("Citizen Reports", "ನಾಗರಿಕ ವರದಿಗಳು"), 0xFF8A5A2D.toInt()) { showCitizenReportsScreen() })
        root.addView(menuButton(label("About Panchayat", "ಪಂಚಾಯತ್ ಬಗ್ಗೆ"), 0xFF5D6F2F.toInt()) { showAboutPanchayatScreen() })
        root.addView(logoutButton())
        setContentView(scroll(root))
    }

    private fun showProjectList() {
        val root = verticalRoot()
        root.addView(title("Grama-Suvidha"))
        root.addView(backToHomeButton())
        if (currentUserName.isNotBlank()) {
            root.addView(body("Welcome, $currentUserName"))
        }
        root.addView(subtitle(label("Digital Notice Board", "ಡಿಜಿಟಲ್ ಸೂಚನಾ ಫಲಕ")))
        root.addView(languageButtons { showProjectList() })
        root.addView(body(label(
            "Track public works, budgets, deadlines, and progress in one transparent view.",
            "ಸಾರ್ವಜನಿಕ ಕಾಮಗಾರಿ, ಬಜೆಟ್, ಗಡುವು ಮತ್ತು ಪ್ರಗತಿಯನ್ನು ಒಂದೇ ಪಾರದರ್ಶಕ ನೋಟದಲ್ಲಿ ನೋಡಿ."
        )))
        root.addView(body(label(
            "Offline support: this project list is cached locally after first load.",
            "ಆಫ್‌ಲೈನ್ ಬೆಂಬಲ: ಮೊದಲ ಲೋಡ್ ನಂತರ ಈ ಯೋಜನೆಗಳ ಪಟ್ಟಿಯನ್ನು ಸ್ಥಳೀಯವಾಗಿ ಉಳಿಸಲಾಗುತ್ತದೆ."
        )))

        projects.forEach { project ->
            root.addView(projectCard(project))
        }

        setContentView(scroll(root))
    }

    private fun showFeedbackScreen(project: VillageProject? = null) {
        val root = verticalRoot()
        root.addView(title(label("Citizen Feedback", "ನಾಗರಿಕ ಪ್ರತಿಕ್ರಿಯೆ")))
        root.addView(backToHomeButton())

        if (project == null) {
            root.addView(body(label(
                "Select a project to rate the work quality and submit feedback.",
                "ಕೆಲಸದ ಗುಣಮಟ್ಟಕ್ಕೆ ರೇಟಿಂಗ್ ಮತ್ತು ಪ್ರತಿಕ್ರಿಯೆ ಸಲ್ಲಿಸಲು ಯೋಜನೆಯನ್ನು ಆಯ್ಕೆ ಮಾಡಿ."
            )))
            projects.forEach { item ->
                root.addView(Button(this).apply {
                    text = item.title(language)
                    setOnClickListener { showFeedbackScreen(item) }
                })
            }
            setContentView(scroll(root))
            return
        }

        val feedbackInput = EditText(this).apply {
            minLines = 4
            hint = label("Write your feedback", "ನಿಮ್ಮ ಪ್ರತಿಕ್ರಿಯೆ ಬರೆಯಿರಿ")
            setPadding(18, 12, 18, 12)
            background = roundedBlock(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(match, wrap).apply { setMargins(0, 8, 0, 12) }
        }

        root.addView(projectImage(project, large = false))
        root.addView(subtitle(project.title(language)))
        root.addView(body(projectDescription(project, language)))
        root.addView(section(label("Rating", "ರೇಟಿಂಗ್")))
        root.addView(ratingRow(project) { showFeedbackScreen(project) })
        root.addView(feedbackInput)
        root.addView(Button(this).apply {
            text = label("Submit Feedback", "ಪ್ರತಿಕ್ರಿಯೆ ಸಲ್ಲಿಸಿ")
            setOnClickListener {
                saveFeedback(
                    context = this@MainActivity,
                    userName = currentUserName.ifBlank { "Unknown citizen" },
                    project = project,
                    rating = ratings[project.id] ?: 0,
                    feedbackText = feedbackInput.text.toString()
                )
                Toast.makeText(this@MainActivity, "Feedback submitted.", Toast.LENGTH_SHORT).show()
                showHomeScreen()
            }
        })
        root.addView(Button(this).apply {
            text = label("Report Issue", "ಸಮಸ್ಯೆ ವರದಿ ಮಾಡಿ")
            setOnClickListener { showReportDialog(project) { showFeedbackScreen(project) } }
        })
        setContentView(scroll(root))
    }

    private fun showLanguageSelectionScreen() {
        val root = verticalRoot()
        root.addView(title(label("Language Selection", "ಭಾಷೆ ಆಯ್ಕೆ")))
        root.addView(backToHomeButton())
        root.addView(body("Switch the app between English and Kannada."))
        root.addView(languageButtons { showLanguageSelectionScreen() })
        root.addView(body(label("Current language: English", "ಪ್ರಸ್ತುತ ಭಾಷೆ: ಕನ್ನಡ")))
        setContentView(scroll(root))
    }

    private fun showOfflineProjectsScreen() {
        val root = verticalRoot()
        root.addView(title(label("Offline Cached Projects", "ಆಫ್‌ಲೈನ್ ಉಳಿಸಿದ ಯೋಜನೆಗಳು")))
        root.addView(backToHomeButton())
        root.addView(body(label(
            "These projects are loaded from the local cache/mock API and remain viewable without internet.",
            "ಈ ಯೋಜನೆಗಳನ್ನು ಸ್ಥಳೀಯ ಕ್ಯಾಶ್/mock API ಯಿಂದ ಲೋಡ್ ಮಾಡಲಾಗಿದೆ ಮತ್ತು ಇಂಟರ್ನೆಟ್ ಇಲ್ಲದಿದ್ದರೂ ನೋಡಬಹುದು."
        )))
        projects.forEach { project ->
            root.addView(offlineProjectCard(project))
        }
        setContentView(scroll(root))
    }

    private fun offlineProjectCard(project: VillageProject): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 20, 24, 20)
            background = roundedBlock(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(match, wrap).apply { setMargins(0, 14, 0, 14) }
        }
        card.addView(section(project.title(language)))
        card.addView(body(projectDescription(project, language)))
        card.addView(projectImage(project, large = false))
        card.addView(body("${label("Budget", "ಬಜೆಟ್")}: ${formatBudget(project.budget)}"))
        card.addView(body("${label("Status", "ಸ್ಥಿತಿ")}: ${project.status(language)}"))
        card.addView(progressBar(project.progress))
        card.addView(body("${project.progress}% ${label("complete", "ಪೂರ್ಣ")}"))
        card.addView(section(label("Before / After Images", "ಹಿಂದೆ / ನಂತರದ ಚಿತ್ರಗಳು")))
        card.addView(beforeAfterImages(project))
        return card
    }

    private fun showAboutPanchayatScreen() {
        val root = verticalRoot()
        root.addView(title(label("About Panchayat", "ಪಂಚಾಯತ್ ಬಗ್ಗೆ")))
        root.addView(backToHomeButton())
        root.addView(projectImage(projects.first(), large = false))
        root.addView(section("Basavanahalli Gram Panchayat"))
        root.addView(body("Village: Basavanahalli"))
        root.addView(body("Taluk: Sample Taluk"))
        root.addView(body("District: Bengaluru Rural"))
        root.addView(body("Panchayat Office Contact: +91 98765 43210"))
        root.addView(body("Email: panchayat@gramasuvidha.in"))
        root.addView(body("Office Hours: 10:00 AM to 5:00 PM, Monday to Saturday"))
        setContentView(scroll(root))
    }

    private fun showReportIssueScreen() {
        val root = verticalRoot()
        root.addView(title(label("Report an Issue", "ಸಮಸ್ಯೆ ವರದಿ ಮಾಡಿ")))
        root.addView(backToHomeButton())
        root.addView(body(label(
            "Select a project and submit what you noticed at the work site.",
            "ಯೋಜನೆಯನ್ನು ಆಯ್ಕೆ ಮಾಡಿ ಮತ್ತು ಕಾಮಗಾರಿ ಸ್ಥಳದಲ್ಲಿ ಗಮನಿಸಿದ ಸಮಸ್ಯೆಯನ್ನು ಸಲ್ಲಿಸಿ."
        )))
        projects.forEach { project ->
            root.addView(Button(this).apply {
                text = "${label("Report", "ವರದಿ")}: ${project.title(language)}"
                setOnClickListener { showReportDialog(project) { showReportIssueScreen() } }
            })
        }
        root.addView(reportsSection(loadReports(this), label("Recent Citizen Reports", "ಇತ್ತೀಚಿನ ನಾಗರಿಕ ವರದಿಗಳು")))
        setContentView(scroll(root))
    }

    private fun showCitizenReportsScreen() {
        val root = verticalRoot()
        root.addView(title(label("Citizen Reports", "ನಾಗರಿಕ ವರದಿಗಳು")))
        root.addView(backToHomeButton())
        root.addView(reportsSection(loadReports(this), label("All Submitted Reports", "ಸಲ್ಲಿಸಿದ ಎಲ್ಲಾ ವರದಿಗಳು")))
        setContentView(scroll(root))
    }

    private fun logoutButton(): View = Button(this).apply {
        text = label("Logout", "ಲಾಗ್ ಔಟ್")
        setOnClickListener {
            sessionPrefs.edit().clear().apply()
            currentUserName = ""
            showLoginScreen()
        }
    }

    private fun backToHomeButton(): View = Button(this).apply {
        text = label("Home", "ಮುಖಪುಟ")
        setOnClickListener { showHomeScreen() }
    }

    private fun menuButton(textValue: String, color: Int, onClick: () -> Unit): View = TextView(this).apply {
        text = textValue
        textSize = 18f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        background = roundedBlock(color)
        isClickable = true
        isFocusable = true
        minHeight = 96
        setPadding(18, 20, 18, 20)
        layoutParams = LinearLayout.LayoutParams(match, wrap).apply { setMargins(0, 10, 0, 10) }
        setOnClickListener {
            Toast.makeText(this@MainActivity, textValue, Toast.LENGTH_SHORT).show()
            onClick()
        }
    }

    private fun dashboardWelcomeCard(): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 20, 24, 20)
            background = roundedBlock(0xFFEAF4EE.toInt())
            layoutParams = LinearLayout.LayoutParams(match, wrap).apply { setMargins(0, 8, 0, 16) }
        }
        card.addView(TextView(this).apply {
            text = label("Welcome, $currentUserName", "ಸ್ವಾಗತ, $currentUserName")
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF2F5F4F.toInt())
        })
        card.addView(TextView(this).apply {
            text = label(
                "Track projects, report issues, and view Panchayat updates.",
                "ಯೋಜನೆಗಳನ್ನು ಗಮನಿಸಿ, ಸಮಸ್ಯೆಗಳನ್ನು ವರದಿ ಮಾಡಿ ಮತ್ತು ಪಂಚಾಯತ್ ನವೀಕರಣಗಳನ್ನು ನೋಡಿ."
            )
            textSize = 15f
            setTextColor(0xFF435149.toInt())
            setPadding(0, 6, 0, 0)
        })
        return card
    }

    private fun showProjectDetail(project: VillageProject) {
        val root = verticalRoot()
        val back = Button(this).apply {
            text = label("Back", "ಹಿಂದೆ")
            setOnClickListener { showProjectList() }
        }
        root.addView(back)
        root.addView(projectImage(project, large = true))
        root.addView(title(project.title(language)))
        root.addView(subtitle(project.status(language)))
        root.addView(body(projectDescription(project, language)))
        root.addView(body("${label("Budget", "ಬಜೆಟ್")}: ${formatBudget(project.budget)}"))
        root.addView(body("${label("Expected", "ನಿರೀಕ್ಷಿತ")}: ${project.completionDate}"))
        root.addView(body("${label("Contractor", "ಗುತ್ತಿಗೆದಾರ")}: ${project.contractor}"))
        root.addView(body("${label("Location", "ಸ್ಥಳ")}: ${project.location(language)}"))

        root.addView(section(label("Progress View", "ಪ್ರಗತಿ ನೋಟ")))
        root.addView(progressBar(project.progress))
        root.addView(body("${project.progress}% ${label("complete", "ಪೂರ್ಣ")}"))

        root.addView(section(label("GenAI Project Insight", "GenAI ಯೋಜನೆ ಒಳನೋಟ")))
        root.addView(body(generateInsight(project, language)))

        root.addView(section(label("Status Updates", "ಸ್ಥಿತಿ ನವೀಕರಣಗಳು")))
        project.updates(language).forEach { update ->
            root.addView(body("• $update"))
        }

        root.addView(section(label("Before / After Images", "ಹಿಂದೆ / ನಂತರದ ಚಿತ್ರಗಳು")))
        root.addView(beforeAfterImages(project))

        root.addView(section(label("Citizen Feedback", "ನಾಗರಿಕ ಪ್ರತಿಕ್ರಿಯೆ")))
        root.addView(ratingRow(project) { showProjectDetail(project) })
        root.addView(Button(this).apply {
            text = label("Open Feedback Screen", "ಪ್ರತಿಕ್ರಿಯೆ ಪರದೆ ತೆರೆಯಿರಿ")
            setOnClickListener { showFeedbackScreen(project) }
        })
        val report = Button(this).apply {
            text = label("Report Issue", "ಸಮಸ್ಯೆ ವರದಿ ಮಾಡಿ")
            setOnClickListener { showReportDialog(project) { showProjectDetail(project) } }
        }
        root.addView(report)
        root.addView(reportsSection(
            reports = loadReports(this).filter { it.projectId == project.id },
            heading = label("Reports for this Project", "ಈ ಯೋಜನೆಯ ವರದಿಗಳು")
        ))

        setContentView(scroll(root))
    }

    private fun projectCard(project: VillageProject): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 20, 24, 20)
            background = roundedBlock(0xFFFFFFFF.toInt())
            setOnClickListener { showProjectDetail(project) }
        }
        card.addView(section(project.title(language)))
        card.addView(projectImage(project, large = false))
        card.addView(body(project.location(language)))
        card.addView(progressBar(project.progress))
        card.addView(body("${project.progress}% • ${project.status(language)}"))
        card.addView(body("${label("Budget", "ಬಜೆಟ್")}: ${formatBudget(project.budget)}"))
        card.addView(body("${label("Expected", "ನಿರೀಕ್ಷಿತ")}: ${project.completionDate}"))
        card.layoutParams = LinearLayout.LayoutParams(match, wrap).apply { setMargins(0, 14, 0, 14) }
        return card
    }

    private fun languageButtons(onLanguageChanged: () -> Unit): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.START
        }
        row.addView(Button(this).apply {
            text = "English"
            isEnabled = language != AppLanguage.English
            setOnClickListener {
                language = AppLanguage.English
                sessionPrefs.edit().putString(KEY_LANGUAGE, "en").apply()
                onLanguageChanged()
            }
        })
        row.addView(Button(this).apply {
            text = "ಕನ್ನಡ"
            isEnabled = language != AppLanguage.Kannada
            setOnClickListener {
                language = AppLanguage.Kannada
                sessionPrefs.edit().putString(KEY_LANGUAGE, "kn").apply()
                onLanguageChanged()
            }
        })
        return row
    }

    private fun ratingRow(project: VillageProject, onChanged: () -> Unit): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val rating = ratings[project.id] ?: 0
        (1..5).forEach { value ->
            row.addView(TextView(this).apply {
                text = if (value <= rating) "★" else "☆"
                textSize = 34f
                setTextColor(0xFFD36B35.toInt())
                setPadding(8, 4, 8, 4)
                setOnClickListener {
                    ratings[project.id] = value
                    onChanged()
                }
            })
        }
        return row
    }

    private fun showReportDialog(project: VillageProject, afterSubmit: () -> Unit) {
        val input = EditText(this).apply {
            minLines = 3
            hint = label("Describe the issue", "ಸಮಸ್ಯೆಯನ್ನು ವಿವರಿಸಿ")
        }
        AlertDialog.Builder(this)
            .setTitle(label("Report Issue", "ಸಮಸ್ಯೆ ವರದಿ"))
            .setMessage(project.title(language))
            .setView(input)
            .setPositiveButton(label("Submit", "ಸಲ್ಲಿಸಿ")) { _, _ ->
                saveIssue(
                    context = this,
                    userName = currentUserName.ifBlank { "Unknown citizen" },
                    userPhone = sessionPrefs.getString(KEY_USER_PHONE, "").orEmpty(),
                    userWard = sessionPrefs.getString(KEY_USER_WARD, "").orEmpty(),
                    project = project,
                    issueText = input.text.toString()
                )
                AlertDialog.Builder(this)
                    .setMessage(label("Issue saved locally for Panchayat review.", "ಪಂಚಾಯತ್ ಪರಿಶೀಲನೆಗಾಗಿ ಸಮಸ್ಯೆಯನ್ನು ಸ್ಥಳೀಯವಾಗಿ ಉಳಿಸಲಾಗಿದೆ."))
                    .setPositiveButton(label("Done", "ಮುಗಿದಿದೆ")) { _, _ -> afterSubmit() }
                    .show()
            }
            .setNegativeButton(label("Cancel", "ರದ್ದು"), null)
            .show()
    }

    private fun reportsSection(reports: List<CitizenReport>, heading: String): View {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 18, 0, 4)
        }
        container.addView(section(heading))
        if (reports.isEmpty()) {
            container.addView(body(label("No citizen reports yet.", "ಇನ್ನೂ ನಾಗರಿಕ ವರದಿಗಳಿಲ್ಲ.")))
            return container
        }
        reports.sortedByDescending { it.createdAt }.forEach { report ->
            container.addView(reportCard(report))
        }
        return container
    }

    private fun reportCard(report: CitizenReport): View {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 18, 22, 18)
            background = roundedBlock(0xFFFFF9EF.toInt())
            layoutParams = LinearLayout.LayoutParams(match, wrap).apply { setMargins(0, 10, 0, 10) }
        }
        card.addView(section(report.projectTitle(language)))
        card.addView(body("${label("Reported by", "ವರದಿ ಮಾಡಿದವರು")}: ${report.userName}"))
        if (report.userWard.isNotBlank()) {
            card.addView(body("${label("Ward / village", "ವಾರ್ಡ್ / ಗ್ರಾಮ")}: ${report.userWard}"))
        }
        if (report.userPhone.isNotBlank()) {
            card.addView(body("${label("Mobile", "ಮೊಬೈಲ್")}: ${report.userPhone}"))
        }
        card.addView(body("${label("Issue", "ಸಮಸ್ಯೆ")}: ${report.issueText}"))
        card.addView(body("${label("Reported on", "ವರದಿ ದಿನಾಂಕ")}: ${formatReportTime(report.createdAt)}"))
        return card
    }

    private fun projectImage(project: VillageProject, large: Boolean): View {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBlock(0xFFFFFFFF.toInt())
            setPadding(0, 0, 0, 8)
            layoutParams = LinearLayout.LayoutParams(match, if (large) 280 else 180).apply { setMargins(0, 8, 0, 12) }
            addView(ImageView(this@MainActivity).apply {
                setImageResource(projectImageRes(project))
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = projectImageLabel(project)
                layoutParams = LinearLayout.LayoutParams(match, 0, 1f)
            })
            addView(TextView(this@MainActivity).apply {
                text = projectImageLabel(project)
                textSize = 13f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(0xFF2F5F4F.toInt())
                setPadding(8, 6, 8, 0)
            })
        }
    }

    private fun beforeAfterImages(project: VillageProject): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        row.addView(photoTile(label("Before", "ಹಿಂದೆ"), projectBeforeImageRes(project), 0, 8, 6, 8))
        row.addView(photoTile(label("After ${project.progress}%", "ನಂತರ ${project.progress}%"), projectImageRes(project), 6, 8, 0, 8))
        return row
    }

    private fun photoTile(labelText: String, imageRes: Int, left: Int, top: Int, right: Int, bottom: Int): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBlock(0xFFFFFFFF.toInt())
            layoutParams = LinearLayout.LayoutParams(0, 170, 1f).apply { setMargins(left, top, right, bottom) }
            addView(ImageView(this@MainActivity).apply {
                setImageResource(imageRes)
                scaleType = ImageView.ScaleType.CENTER_CROP
                contentDescription = labelText
                layoutParams = LinearLayout.LayoutParams(match, 0, 1f)
            })
            addView(TextView(this@MainActivity).apply {
                text = labelText
                textSize = 13f
                gravity = Gravity.CENTER
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(0xFF333A35.toInt())
                setPadding(4, 4, 4, 4)
            })
        }

    private fun scroll(child: View): View = ScrollView(this).apply {
        isFillViewport = true
        isVerticalScrollBarEnabled = true
        overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        addView(child, ViewGroup.LayoutParams(match, wrap))
    }

    private fun verticalRoot(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(28, 36, 28, 72)
        setBackgroundColor(0xFFF7F8F2.toInt())
        layoutParams = ViewGroup.LayoutParams(match, wrap)
    }

    private fun title(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 28f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(0xFF1F2A24.toInt())
        setPadding(0, 0, 0, 6)
    }

    private fun subtitle(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 18f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(0xFF2F5F4F.toInt())
        setPadding(0, 0, 0, 16)
    }

    private fun section(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 19f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(0xFF1F2A24.toInt())
        setPadding(0, 12, 0, 8)
    }

    private fun body(text: String): TextView = TextView(this).apply {
        this.text = text
        textSize = 16f
        setTextColor(0xFF333A35.toInt())
        setPadding(0, 4, 0, 8)
        setLineSpacing(0f, 1.12f)
    }

    private fun progressBar(progress: Int): ProgressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
        max = 100
        this.progress = progress
        layoutParams = LinearLayout.LayoutParams(match, 22).apply { setMargins(0, 8, 0, 8) }
        progressTintList = android.content.res.ColorStateList.valueOf(progressColor(progress))
        progressBackgroundTintList = android.content.res.ColorStateList.valueOf(0xFFE1E7DD.toInt())
    }

    private fun logoMark(): TextView = TextView(this).apply {
        text = "GS"
        textSize = 42f
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        background = roundedBlock(0xFF2F5F4F.toInt())
        layoutParams = LinearLayout.LayoutParams(150, 150)
    }

    private fun loginInput(hintText: String, inputKind: Int): EditText = EditText(this).apply {
        hint = hintText
        inputType = inputKind
        setSingleLine(true)
        setPadding(18, 12, 18, 12)
        background = roundedBlock(0xFFFFFFFF.toInt())
        layoutParams = LinearLayout.LayoutParams(match, wrap).apply { setMargins(0, 0, 0, 12) }
    }

    private fun label(en: String, kn: String): String = if (language == AppLanguage.Kannada) kn else en

    private companion object {
        const val match = ViewGroup.LayoutParams.MATCH_PARENT
        const val wrap = ViewGroup.LayoutParams.WRAP_CONTENT
        const val KEY_USER_NAME = "user_name"
        const val KEY_USER_PHONE = "user_phone"
        const val KEY_USER_WARD = "user_ward"
        const val KEY_LANGUAGE = "language"
        const val SPLASH_DELAY_MS = 2500L
    }
}

data class VillageProject(
    val id: String,
    val titleEn: String,
    val titleKn: String,
    val budget: Int,
    val completionDate: String,
    val statusEn: String,
    val statusKn: String,
    val progress: Int,
    val contractor: String,
    val locationEn: String,
    val locationKn: String,
    val updatesEn: List<String>,
    val updatesKn: List<String>
)

data class CitizenReport(
    val projectId: String,
    val projectTitleEn: String,
    val projectTitleKn: String,
    val userName: String,
    val userPhone: String,
    val userWard: String,
    val issueText: String,
    val createdAt: Long
)

enum class AppLanguage { English, Kannada }

class ProjectRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("grama_suvidha_cache", Context.MODE_PRIVATE)

    fun loadProjects(): List<VillageProject> {
        val cached = prefs.getString(KEY_PROJECTS_JSON, null)
        val json = cached ?: context.assets.open("projects.json").bufferedReader().use { it.readText() }
            .also { prefs.edit().putString(KEY_PROJECTS_JSON, it).apply() }
        return parseProjects(json)
    }

    private fun parseProjects(json: String): List<VillageProject> {
        val array = JSONObject(json).getJSONArray("projects")
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(
                    VillageProject(
                        id = item.getString("id"),
                        titleEn = item.getString("titleEn"),
                        titleKn = item.getString("titleKn"),
                        budget = item.getInt("budget"),
                        completionDate = item.getString("completionDate"),
                        statusEn = item.getString("statusEn"),
                        statusKn = item.getString("statusKn"),
                        progress = item.getInt("progress").coerceIn(0, 100),
                        contractor = item.getString("contractor"),
                        locationEn = item.getString("locationEn"),
                        locationKn = item.getString("locationKn"),
                        updatesEn = item.getJSONArray("updatesEn").toStringList(),
                        updatesKn = item.getJSONArray("updatesKn").toStringList()
                    )
                )
            }
        }
    }

    private fun org.json.JSONArray.toStringList(): List<String> = buildList {
        for (index in 0 until length()) add(getString(index))
    }

    private companion object {
        const val KEY_PROJECTS_JSON = "projects_json"
    }
}

fun VillageProject.title(language: AppLanguage) = if (language == AppLanguage.Kannada) titleKn else titleEn

fun VillageProject.status(language: AppLanguage) = if (language == AppLanguage.Kannada) statusKn else statusEn

fun VillageProject.location(language: AppLanguage) = if (language == AppLanguage.Kannada) locationKn else locationEn

fun VillageProject.updates(language: AppLanguage) = if (language == AppLanguage.Kannada) updatesKn else updatesEn

fun CitizenReport.projectTitle(language: AppLanguage) =
    if (language == AppLanguage.Kannada && projectTitleKn.isNotBlank()) projectTitleKn else projectTitleEn

fun projectImageRes(project: VillageProject): Int = when {
    project.id.contains("road") -> R.drawable.project_road
    project.id.contains("water") -> R.drawable.project_borewell
    project.id.contains("pond") -> R.drawable.project_pond
    project.id.contains("hall") -> R.drawable.project_hall
    else -> R.drawable.project_road
}

fun projectBeforeImageRes(project: VillageProject): Int = when {
    project.id.contains("road") -> R.drawable.project_pond
    project.id.contains("water") -> R.drawable.project_pond
    project.id.contains("pond") -> R.drawable.project_road
    project.id.contains("hall") -> R.drawable.project_road
    else -> R.drawable.project_pond
}

fun projectImageLabel(project: VillageProject): String = when {
    project.id.contains("road") -> "ROAD WORK"
    project.id.contains("water") -> "BOREWELL"
    project.id.contains("pond") -> "POND WORK"
    project.id.contains("hall") -> "COMMUNITY HALL"
    else -> "PROJECT SITE"
}

fun projectDescription(project: VillageProject, language: AppLanguage): String {
    if (language == AppLanguage.Kannada) {
        return "${project.titleKn} ಯೋಜನೆಯು ${project.locationKn} ಪ್ರದೇಶದ ಗ್ರಾಮೀಣ ಸೌಲಭ್ಯವನ್ನು ಸುಧಾರಿಸಲು ರೂಪಿಸಲಾಗಿದೆ. ನಾಗರಿಕರು ಬಜೆಟ್, ಗಡುವು, ಸ್ಥಿತಿ ಮತ್ತು ಪ್ರಗತಿಯನ್ನು ಪರಿಶೀಲಿಸಬಹುದು."
    }
    return "${project.titleEn} improves public infrastructure at ${project.locationEn}. Citizens can review the budget, completion date, current status, progress percentage, and site updates for better transparency."
}

fun formatBudget(amount: Int): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

fun formatReportTime(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date(timestamp))

fun progressColor(progress: Int): Int = when {
    progress >= 70 -> 0xFF2F7D57.toInt()
    progress >= 45 -> 0xFFD36B35.toInt()
    else -> 0xFF9A3D38.toInt()
}

fun generateInsight(project: VillageProject, language: AppLanguage): String {
    val pace = when {
        project.progress >= 70 -> if (language == AppLanguage.Kannada) "ಚೆನ್ನಾಗಿ ಮುಂದುವರಿಯುತ್ತಿದೆ ಮತ್ತು ಅಂತಿಮ ಪರಿಶೀಲನೆ ಮುಖ್ಯವಾಗಿದೆ." else "is moving well and mainly needs final verification."
        project.progress >= 45 -> if (language == AppLanguage.Kannada) "ಮಧ್ಯ ಹಂತದಲ್ಲಿದೆ ಮತ್ತು ನಾಗರಿಕರು ವಾರಕ್ಕೊಮ್ಮೆ ಪರಿಶೀಲಿಸಬೇಕು." else "is midway and should be reviewed weekly by citizens."
        else -> if (language == AppLanguage.Kannada) "ಆರಂಭಿಕ ಹಂತದಲ್ಲಿದೆ, ಆದ್ದರಿಂದ ಹತ್ತಿರದಿಂದ ಗಮನಿಸಬೇಕು." else "needs closer monitoring because early-stage work can slip quietly."
    }
    return if (language == AppLanguage.Kannada) {
        "${project.titleKn} $pace ಪ್ರಸ್ತುತ ಪ್ರಗತಿ ${project.progress}%. ಮುಂದಿನ ಸಾರ್ವಜನಿಕ ಪರಿಶೀಲನೆಯಲ್ಲಿ ಗುಣಮಟ್ಟ ಮತ್ತು ಗಡುವಿನ ಬಗ್ಗೆ ಪ್ರಶ್ನಿಸಿ."
    } else {
        "${project.titleEn} $pace Current progress is ${project.progress}%. At the next public review, ask about site quality, timeline confidence, and pending approvals."
    }
}

fun loadReports(context: Context): List<CitizenReport> {
    val prefs = context.getSharedPreferences("grama_suvidha_cache", Context.MODE_PRIVATE)
    val array = JSONArray(prefs.getString("reported_issues", "[]"))
    return buildList {
        for (index in 0 until array.length()) {
            val item = array.getJSONObject(index)
            val fallbackProject = item.optString("projectId", "Unknown project")
            add(
                CitizenReport(
                    projectId = item.optString("projectId"),
                    projectTitleEn = item.optString("projectTitleEn", fallbackProject),
                    projectTitleKn = item.optString("projectTitleKn", item.optString("projectTitleEn", fallbackProject)),
                    userName = item.optString("userName", "Unknown citizen"),
                    userPhone = item.optString("userPhone"),
                    userWard = item.optString("userWard"),
                    issueText = item.optString("issue", item.optString("issueText")),
                    createdAt = item.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }
    }
}

fun saveIssue(
    context: Context,
    userName: String,
    userPhone: String,
    userWard: String,
    project: VillageProject,
    issueText: String
) {
    val prefs = context.getSharedPreferences("grama_suvidha_cache", Context.MODE_PRIVATE)
    val issues = JSONArray(prefs.getString("reported_issues", "[]"))
    val report = JSONObject()
        .put("projectId", project.id)
        .put("projectTitleEn", project.titleEn)
        .put("projectTitleKn", project.titleKn)
        .put("userName", userName)
        .put("userPhone", userPhone)
        .put("userWard", userWard)
        .put("issue", issueText)
        .put("createdAt", System.currentTimeMillis())
    issues.put(report)
    prefs.edit().putString("reported_issues", issues.toString()).apply()
    syncDocumentToFirestore("citizen_reports", report)
}

fun saveFeedback(
    context: Context,
    userName: String,
    project: VillageProject,
    rating: Int,
    feedbackText: String
) {
    val prefs = context.getSharedPreferences("grama_suvidha_cache", Context.MODE_PRIVATE)
    val feedback = JSONArray(prefs.getString("citizen_feedback", "[]"))
    val feedbackDocument = JSONObject()
        .put("projectId", project.id)
        .put("projectTitleEn", project.titleEn)
        .put("userName", userName)
        .put("rating", rating)
        .put("feedback", feedbackText)
        .put("createdAt", System.currentTimeMillis())
    feedback.put(feedbackDocument)
    prefs.edit().putString("citizen_feedback", feedback.toString()).apply()
    syncDocumentToFirestore("citizen_feedback", feedbackDocument)
}

fun syncDocumentToFirestore(collectionName: String, document: JSONObject) {
    try {
        val firestoreClass = Class.forName("com.google.firebase.firestore.FirebaseFirestore")
        val db = firestoreClass.getMethod("getInstance").invoke(null)
        val collection = db.javaClass.getMethod("collection", String::class.java).invoke(db, collectionName)
        collection.javaClass.getMethod("add", Any::class.java).invoke(collection, document.toMap())
    } catch (_: Throwable) {
        // Firebase is optional until google-services.json and Firebase SDKs are available.
    }
}

fun JSONObject.toMap(): Map<String, Any> {
    val map = mutableMapOf<String, Any>()
    val keys = keys()
    while (keys.hasNext()) {
        val key = keys.next()
        if (!isNull(key)) {
            map[key] = get(key)
        }
    }
    return map
}

fun android.graphics.drawable.GradientDrawable.withStroke(): android.graphics.drawable.GradientDrawable = apply {
    setStroke(1, 0xFFE3E6DF.toInt())
}

fun roundedBlock(color: Int): android.graphics.drawable.GradientDrawable =
    android.graphics.drawable.GradientDrawable().apply {
        setColor(color)
        cornerRadius = 18f
    }.withStroke()
