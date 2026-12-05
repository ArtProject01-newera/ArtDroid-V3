package com.alfadesk.artdroid;

import com.alfadesk.artdroid.apps.CalculatorView;
import com.alfadesk.artdroid.model.AppEntry;
import com.alfadesk.artdroid.model.DesktopItem;
import com.alfadesk.artdroid.model.WebAppEntry;
import com.alfadesk.artdroid.settings.SettingsCategory;
import com.alfadesk.artdroid.utils.DisplayProfileHelper;
import com.alfadesk.artdroid.utils.ThemeHelper;

import org.json.JSONObject;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class ArtDroidUnitTest {

    @Test
    public void calculatorEvaluatesArithmeticCorrectly() {
        assertEquals(14.0, CalculatorView.evaluateExpression("2+3*4"), 0.0001);
        assertEquals(20.0, CalculatorView.evaluateExpression("(2+3)*4"), 0.0001);
        assertEquals("25", CalculatorView.formatResult(CalculatorView.evaluateExpression("100/4")));
    }

    @Test
    public void desktopItemSerializesAndDeserializesCleanly() throws Exception {
        DesktopItem folder = DesktopItem.createFolder("Work", 2, 3, 1);
        folder.children.add(DesktopItem.createBuiltin("Notes", "notes", 0, 0, 1));
        folder.children.add(DesktopItem.createWeb("Google", "https://www.google.com", 0, 0, 1));

        JSONObject json = folder.toJson();
        DesktopItem restored = DesktopItem.fromJson(json);

        assertEquals(DesktopItem.TYPE_FOLDER, restored.type);
        assertEquals("Work", restored.title);
        assertEquals(2, restored.gridCol);
        assertEquals(3, restored.gridRow);
        assertEquals(1, restored.workspaceIndex);
        assertEquals(2, restored.children.size());
        assertEquals("Notes", restored.children.get(0).title);
        assertEquals("https://www.google.com", restored.children.get(1).url);
    }

    @Test
    public void widgetDesktopItemsPreserveNoteTextAndType() throws Exception {
        DesktopItem note = DesktopItem.createNoteWidget("Meeting 14:00", 3, 1, 2);
        DesktopItem tools = DesktopItem.createToolsWidget(4, 2, 2);

        DesktopItem restoredNote = DesktopItem.fromJson(note.toJson());
        DesktopItem restoredTools = DesktopItem.fromJson(tools.toJson());

        assertEquals(DesktopItem.TYPE_WIDGET_NOTE, restoredNote.type);
        assertEquals("Meeting 14:00", restoredNote.noteText);
        assertEquals(2, restoredNote.workspaceIndex);
        assertEquals(DesktopItem.TYPE_WIDGET_TOOLS, restoredTools.type);
    }

    @Test
    public void webAppEntryRoundTripsJson() throws Exception {
        WebAppEntry entry = new WebAppEntry("GitHub", "https://github.com", true, false);
        WebAppEntry restored = WebAppEntry.fromJson(entry.toJson());

        assertEquals("GitHub", restored.name);
        assertEquals("https://github.com", restored.url);
        assertTrue(restored.desktopMode);
        assertFalse(restored.openFloating);
    }

    @Test
    public void displayProfilesExposeExpectedKeys() {
        assertEquals("auto", DisplayProfileHelper.PROFILE_AUTO);
        assertEquals("phone_compact", DisplayProfileHelper.PROFILE_PHONE_COMPACT);
        assertEquals("phone_standard", DisplayProfileHelper.PROFILE_PHONE_STANDARD);
        assertEquals("tablet_hd", DisplayProfileHelper.PROFILE_TABLET_HD);
        assertEquals("desktop_pc", DisplayProfileHelper.PROFILE_DESKTOP_PC);
        assertEquals(1.0f, DisplayProfileHelper.getFontMultiplier(null), 0.001f);
    }

    @Test
    public void appEntryGeneratesConsistentUniqueKeys() {
        AppEntry builtin = AppEntry.builtin("Calculator", "calculator");
        assertTrue(builtin.isBuiltin);
        assertEquals("builtin:calculator", builtin.getUniqueKey());

        AppEntry ext = new AppEntry("Sample", "com.example.app", "com.example.app.MainActivity");
        assertEquals("com.example.app/com.example.app.MainActivity", ext.getUniqueKey());
        assertEquals("Sample", ext.originalLabel);
        ext.label = "Custom Sample";
        assertEquals("Sample", ext.originalLabel);
    }

    @Test
    public void fileManagerFormatsByteSizes() {
        assertEquals("512 B", FileManager.formatSize(512));
        assertEquals("1.0 KB", FileManager.formatSize(1024));
        assertEquals("1.0 MB", FileManager.formatSize(1024 * 1024));
    }

    @Test
    public void themeHelperResolvesDistinctLightAndDarkAccents() {
        assertEquals(8, ThemeHelper.ACCENT_KEYS.length);
        for (String key : ThemeHelper.ACCENT_KEYS) {
            int light = ThemeHelper.resolveAccentColor(key, false);
            int dark = ThemeHelper.resolveAccentColor(key, true);
            assertNotEquals(light, dark);
        }
        assertEquals(0xFF0078D4, ThemeHelper.resolveAccentColor("unknown", false));
        assertEquals(0xFF60CDFF, ThemeHelper.resolveAccentColor("unknown", true));
        assertTrue(ThemeHelper.isDarkModeValue(null, 2));
        assertFalse(ThemeHelper.isDarkModeValue(null, 1));
        assertFalse(ThemeHelper.isDarkModeValue(null, 0));
    }

    @Test
    public void settingsCategoriesCoverAllSeventeenSectionsAndSearchIndex() {
        assertEquals(17, SettingsCategory.values().length);
        SettingsCategory[] nav = SettingsCategory.getMainNavCategories();
        SettingsCategory[] homeGrid = SettingsCategory.getHomeGridCategories();
        assertEquals(16, nav.length);
        assertEquals(16, homeGrid.length);

        Set<SettingsCategory> combined = new HashSet<>(Arrays.asList(nav));
        combined.add(SettingsCategory.ABOUT);
        assertEquals(17, combined.size());

        List<SettingsCategory.SearchEntry> entries = SettingsCategory.buildSearchIndex();
        assertTrue(entries.size() >= 40);
    }
}
