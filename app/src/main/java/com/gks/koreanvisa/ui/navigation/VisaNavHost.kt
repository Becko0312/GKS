package com.gks.koreanvisa.ui.navigation

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gks.koreanvisa.core.model.FormSection
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.validation.validate
import com.gks.koreanvisa.pdf.PdfGenerator
import com.gks.koreanvisa.ui.screens.AboutScreen
import com.gks.koreanvisa.ui.screens.AssistanceSection
import com.gks.koreanvisa.ui.screens.ContactSection
import com.gks.koreanvisa.ui.screens.DeclarationSection
import com.gks.koreanvisa.ui.screens.EducationSection
import com.gks.koreanvisa.ui.screens.EmploymentSection
import com.gks.koreanvisa.ui.screens.FundingSection
import com.gks.koreanvisa.ui.screens.HomeScreen
import com.gks.koreanvisa.ui.screens.InvitationSection
import com.gks.koreanvisa.ui.screens.MaritalSection
import com.gks.koreanvisa.ui.screens.PassportSection
import com.gks.koreanvisa.ui.screens.PersonalSection
import com.gks.koreanvisa.ui.screens.ReviewScreen
import com.gks.koreanvisa.ui.screens.SectionScaffold
import com.gks.koreanvisa.ui.screens.VisaSection
import com.gks.koreanvisa.ui.screens.VisitSection
import com.gks.koreanvisa.viewmodel.VisaViewModel

private const val SECTION_COUNT = 12

@Composable
fun VisaNavHost(viewModel: VisaViewModel) {
    val navController = rememberNavController()
    val app by viewModel.application.collectAsState()
    val hasDraft by viewModel.hasSavedDraft.collectAsState()
    val context = LocalContext.current

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                hasDraft = hasDraft,
                onStartNew = { viewModel.startNew(); navController.navigate("section/0") },
                onContinue = { viewModel.loadDraft(); navController.navigate("section/0") },
                onLoadExample = { viewModel.loadSample(); navController.navigate("review") },
                onAbout = { navController.navigate("about") },
            )
        }
        composable("about") {
            AboutScreen(onBack = { navController.popBackStack() })
        }
        composable("review") {
            ReviewScreen(
                app = app,
                onBack = { navController.popBackStack() },
                onEditSection = { index -> navController.navigate("section/$index") },
                onExport = { exportAndShare(context, app) },
            )
        }
        composable(
            route = "section/{index}",
            arguments = listOf(navArgument("index") { type = NavType.IntType }),
        ) { entry ->
            val index = entry.arguments?.getInt("index") ?: 0
            SectionScreen(
                app = app,
                index = index,
                update = viewModel::update,
                onBack = {
                    if (index == 0) navController.popBackStack("home", inclusive = false)
                    else navController.navigate("section/${index - 1}")
                },
                onNext = {
                    if (index == SECTION_COUNT - 1) navController.navigate("review")
                    else navController.navigate("section/${index + 1}")
                },
            )
        }
    }
}

@Composable
private fun SectionScreen(
    app: VisaApplication,
    index: Int,
    update: (transform: (VisaApplication) -> VisaApplication) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val section = FormSection.entries[index]
    val errors = validate(app).filter { it.section == section }
    val nextLabel = if (index == SECTION_COUNT - 1) "Review / 검토" else "Next / 다음"

    SectionScaffold(
        title = section.heading(),
        stepIndex = index,
        stepCount = SECTION_COUNT,
        errors = errors,
        nextLabel = nextLabel,
        onBack = onBack,
        onNext = onNext,
    ) {
        when (index) {
            0 -> PersonalSection(app, update)
            1 -> VisaSection(app, update)
            2 -> PassportSection(app, update)
            3 -> ContactSection(app, update)
            4 -> MaritalSection(app, update)
            5 -> EducationSection(app, update)
            6 -> EmploymentSection(app, update)
            7 -> VisitSection(app, update)
            8 -> InvitationSection(app, update)
            9 -> FundingSection(app, update)
            10 -> AssistanceSection(app, update)
            11 -> DeclarationSection(app, update)
        }
    }
}

private fun exportAndShare(context: Context, app: VisaApplication) {
    val name = app.personal.familyNameEn.ifBlank { "applicant" }
        .replace(Regex("[^A-Za-z0-9]"), "_")
    val fileName = "korean_visa_${name}.pdf"
    val file = PdfGenerator.generate(context, app, fileName)
    Toast.makeText(context, "PDF created: ${file.name}", Toast.LENGTH_SHORT).show()
    val chooser = Intent.createChooser(PdfGenerator.shareIntent(context, file), "Share PDF")
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(chooser)
}
