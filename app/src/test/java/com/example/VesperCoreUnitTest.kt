package com.example

import com.example.data.PackageCatalog
import com.example.model.AccentPreset
import com.example.model.IdeSettings
import com.example.model.MultiviewConfig
import com.example.model.PackageEcosystem
import com.example.model.SupportedLanguage
import com.example.model.ThemeMode
import com.example.model.ViewportMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VesperCoreUnitTest {

    @Test
    fun `supported language resolves extensions accurately`() {
        assertEquals(SupportedLanguage.PYTHON, SupportedLanguage.fromFileName("train_cnn.py"))
        assertEquals(SupportedLanguage.C, SupportedLanguage.fromFileName("kernel.c"))
        assertEquals(SupportedLanguage.CPP, SupportedLanguage.fromFileName("engine.cpp"))
        assertEquals(SupportedLanguage.RUST, SupportedLanguage.fromFileName("main.rs"))
        assertEquals(SupportedLanguage.HTML, SupportedLanguage.fromFileName("index.html"))
        assertEquals(SupportedLanguage.CSS, SupportedLanguage.fromFileName("styles.css"))
        assertEquals(SupportedLanguage.JAVASCRIPT, SupportedLanguage.fromFileName("app.js"))
        assertEquals(SupportedLanguage.REACT_JSX, SupportedLanguage.fromFileName("App.jsx"))
        assertEquals(SupportedLanguage.REACT_TSX, SupportedLanguage.fromFileName("Dashboard.tsx"))
        assertEquals(SupportedLanguage.CUSTOM, SupportedLanguage.fromFileName("config.toml"))
    }

    @Test
    fun `package catalog resolves custom smart packages`() {
        assertTrue(PackageCatalog.initialPackages.isNotEmpty())
        val custom = PackageCatalog.synthesizeSmartPackage("torchvision")
        assertEquals("torchvision", custom.name)
        assertTrue(custom.isCustomResolved)
        assertEquals(PackageEcosystem.PYTHON_PIP, custom.ecosystem)
        assertTrue(custom.installCommand.contains("torchvision"))
    }

    @Test
    fun `default ide settings and multiview weights are valid`() {
        val settings = IdeSettings()
        assertEquals(ThemeMode.DARK, settings.themeMode)
        assertEquals(AccentPreset.INDIGO, settings.accentPreset)
        assertEquals(ViewportMode.AUTO, settings.viewportMode)
        assertFalse(settings.floatingTabEnabled)
        assertEquals(12, settings.editorFontSizeSp)
        assertEquals(4, settings.tabWidthSpaces)

        val mv = MultiviewConfig()
        assertEquals(1.0f, mv.editorWeight + mv.previewWeight + mv.terminalWeight, 0.01f)
    }
}
