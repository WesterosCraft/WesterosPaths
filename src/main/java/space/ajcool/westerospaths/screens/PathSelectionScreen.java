package space.ajcool.westerospaths.screens;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import space.ajcool.westerospaths.WesterosPathsClient;
import space.ajcool.westerospaths.books.ChapterFilter;
import space.ajcool.westerospaths.books.ChapterFilterWidgets;
import space.ajcool.westerospaths.books.ChapterSearchBox;
import space.ajcool.westerospaths.core.data.Journal;
import space.ajcool.westerospaths.core.data.config.client.ClientConfig;
import space.ajcool.westerospaths.core.data.config.shared.ChapterData;
import space.ajcool.westerospaths.core.data.config.shared.Color;
import space.ajcool.westerospaths.core.data.config.shared.PathData;
import space.ajcool.westerospaths.core.integration.DaylightCycles;
import space.ajcool.westerospaths.core.integration.Waypoints;
import space.ajcool.westerospaths.core.integration.Weathers;
import space.ajcool.westerospaths.paths.Paths;
import space.ajcool.westerospaths.paths.movement.AutoWalker;
import space.ajcool.westerospaths.paths.rendering.ProximityRenderer;
import space.ajcool.westerospaths.paths.rendering.TrailRenderer;
import space.ajcool.westerospaths.paths.rendering.objects.AnimatedMessage;
import space.ajcool.westerospaths.screens.layout.ScreenLayout;
import space.ajcool.westerospaths.screens.widgets.ChapterStepper;
import space.ajcool.westerospaths.screens.widgets.CheckboxRow;
import space.ajcool.westerospaths.screens.widgets.DropdownWidget;
import space.ajcool.westerospaths.screens.widgets.TextWidget;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Screen for selecting and managing which path and chapter the player is currently following.
 * Provides controls for toggling trail display, proximity messages, chapter titles, waypoints,
 * and adjusting animation speeds and appearance settings.
 */
@Environment(value = EnvType.CLIENT)
public class PathSelectionScreen extends WesterosPathsScreen {

    /** Horizontal gap between left and right UI columns. */
    private static final int COLUMNS_SPACING = 10;

    /** Vertical spacing between consecutive UI elements. */
    private static final int UI_ELEMENT_SPACING = 5;

    /** Standard width for most UI elements. */
    private static final int UI_ELEMENT_WIDTH = 155;

    /** Standard height for most UI elements. */
    private static final int UI_ELEMENT_HEIGHT = 20;

    /** Vertical gap between UI sections. */
    private static final int UI_SEPARATOR_SPACING = 10;

    /** Vertical spacing below the title. */
    private static final int TITLE_SPACING = 20;

    /**
     * Extra space between the filter row and the path menu, for the menu titles.
     */
    private static final int FILTER_SPACING = 12;

    /** Screens lower than this, in GUI pixels, get tighter rows so the whole menu fits. */
    private static final int COMPACT_SCREEN_HEIGHT = 330;

    /** Multiplier applied to proximity message display speed. */

    private final double proximityTextSpeedMultiplier;

    /** Client preference controlling auto-walk speed relative to vanilla walking. */
    private final double autoWalkSpeedFactor;

    /** Shader-provided light radius used while the Pathfinder is held. */
    private final int pathfinderLightRadius;

    /** Duration in milliseconds that chapter titles remain visible on screen. */
    private final float titleDisplaySpeed;

    /** ID of the currently selected path. */
    private String selectedPathId;

    /** ID of the currently selected chapter within the selected path. */
    private String selectedChapterId;

    /** Whether proximity messages are enabled for display. */
    private boolean showProximityMessages;

    /** Whether chapter titles are shown when entering a chapter. */
    private boolean showChapterTitles;

    /** Whether waypoint markers are displayed along the trail. */
    private boolean showTrailWaypoints;

    /** Whether the client allows followed trail markers to change time and weather. */
    private boolean useDynamicEnvironment;

    /** Whether vanilla interface elements are hidden while holding the Pathfinder. */
    private boolean hideInterface;

    /** Slider widget for adjusting proximity message display speed. */
    private AbstractSliderButton proximityTextSpeedSlider;

    /** Slider widget for adjusting chapter title display duration. */
    private AbstractSliderButton titleDisplaySpeedSlider;

    /**
     * Initializes a new path selection screen with the current player's configuration state.
     */
    public PathSelectionScreen() {
        super(Component.literal(Component.translatable("westerospaths.client.configuration.screens.path_selection").getString()));
        this.selectedPathId = WesterosPathsClient.CONFIG.getSelectedPathId();
        this.selectedChapterId = WesterosPathsClient.CONFIG.getCurrentChapterId();
        this.showProximityMessages = WesterosPathsClient.CONFIG.showProximityMessages();
        this.showTrailWaypoints = WesterosPathsClient.CONFIG.showTrailWaypoints();
        this.showChapterTitles = WesterosPathsClient.CONFIG.showChapterTitles();
        this.useDynamicEnvironment = WesterosPathsClient.CONFIG.useDynamicEnvironment();
        this.hideInterface = WesterosPathsClient.CONFIG.hideInterface();
        this.proximityTextSpeedMultiplier = WesterosPathsClient.CONFIG.getProximityTextSpeedMultiplier();
        this.autoWalkSpeedFactor = WesterosPathsClient.CONFIG.getAutoWalkSpeedFactor();
        this.pathfinderLightRadius = WesterosPathsClient.CONFIG.getPathfinderLightRadius();
        this.titleDisplaySpeed = WesterosPathsClient.CONFIG.getChapterTitleDisplaySpeed();
    }

    /**
     * Initializes and lays out all UI elements for the path selection screen.
     */
    @Override
    protected void init() {
        int center = width / 2;
        int y = 0;

        PathData currentPath = WesterosPathsClient.CONFIG.getPath(selectedPathId);
        ChapterData currentChapter = WesterosPathsClient.CONFIG.getCurrentChapter();

        String currentChapterName = currentChapter != null ? currentChapter.getName() : "0";
        String currentPathName = currentPath != null ? currentPath.getName() : Component.translatable("westerospaths.client.configuration.screens.generic_path").toString();

        this.addRenderableWidget(TextWidget.create()
                .setX(center - 160)
                .setY(y)
                .setWidth(320)
                .setHeight(20)
                .setMessage(Component.literal(Component.translatable("westerospaths.client.configuration.screens.path_selection.current_path_chapter", currentChapterName).getString())
                        .append(Component.literal(Component.translatable(currentPathName).getString())
                                .withStyle(Style.EMPTY.withColor(currentPath != null ? currentPath.getPrimaryColor().asHex() : Color.fromRgb(100, 100, 100).asHex()))))
                .build()
        );

        var horizontalHalfCenterGap = COLUMNS_SPACING / 2;
        boolean compact = height < COMPACT_SCREEN_HEIGHT;
        var uiElementVerticalGap = UI_ELEMENT_HEIGHT + (compact ? 2 : UI_ELEMENT_SPACING);

        int left = center - UI_ELEMENT_WIDTH - horizontalHalfCenterGap;
        y += uiElementVerticalGap + (compact ? 4 : TITLE_SPACING);
        this.addRenderableWidget(initializePathSelectionDropDown(left, y));
        this.addRenderableWidget(new ChapterSearchBox(center + horizontalHalfCenterGap, y, UI_ELEMENT_WIDTH - 72, UI_ELEMENT_HEIGHT, UI_ELEMENT_WIDTH - 72 + 100,
                text -> ChapterFilter.PLAYER.search(WesterosPathsClient.CONFIG.getPaths(), PathData::getVisibleChapters, text),
                match -> selectPath(match.path(), match.chapter())));
        this.addRenderableWidget(ChapterFilterWidgets.showButton(ChapterFilter.PLAYER, center + horizontalHalfCenterGap + UI_ELEMENT_WIDTH - 70, y, 70, UI_ELEMENT_HEIGHT, false, this::rebuildWidgets));

        y += uiElementVerticalGap + FILTER_SPACING;
        ChapterFilter.PLAYER.follow(currentChapter);
        List<ChapterData> pathChapters = currentPath == null ? List.of() : currentPath.getVisibleChapters();
        this.addRenderableWidget(ChapterFilterWidgets.bookFilter(ChapterFilter.PLAYER, pathChapters, left, y, UI_ELEMENT_WIDTH, UI_ELEMENT_HEIGHT, false, book -> {
            ChapterData chapter = ChapterFilter.PLAYER.pickBook(book, currentChapter, pathChapters);
            if (chapter == currentChapter) this.rebuildWidgets();
            else selectChapter(chapter);
        }));
        this.initializeChapterSelectionDropDown(center + horizontalHalfCenterGap, y, currentPath, currentChapter);
        this.addRenderableWidget(initializeReturnToChapterStartButton(center - UI_ELEMENT_WIDTH - horizontalHalfCenterGap, y += uiElementVerticalGap));
        this.addRenderableWidget(initializeReturnToPathButton(center + horizontalHalfCenterGap, y));

        // Horizontal Gap

        this.addCheckboxRow(initializeProximityTextToggle(center - UI_ELEMENT_WIDTH - horizontalHalfCenterGap, y += uiElementVerticalGap + (compact ? 4 : UI_SEPARATOR_SPACING)));
        proximityTextSpeedSlider = this.addRenderableWidget(initializeProximityTextSpeedMultiplierSlider(center + horizontalHalfCenterGap, y));
        this.addCheckboxRow(initializeChapterTitleDisplayToggle(center - UI_ELEMENT_WIDTH - horizontalHalfCenterGap, y += uiElementVerticalGap));
        titleDisplaySpeedSlider = this.addRenderableWidget(initializeTitleDisplaySpeedSlider(center + horizontalHalfCenterGap, y));

        this.addRenderableWidget(initializeAutoWalkKeybindLabel(center - UI_ELEMENT_WIDTH - horizontalHalfCenterGap, y += uiElementVerticalGap));
        this.addRenderableWidget(initializeAutoWalkKeybindButton(center + horizontalHalfCenterGap, y));
        this.addRenderableWidget(initializeAutoWalkSpeedSlider(center - UI_ELEMENT_WIDTH - horizontalHalfCenterGap, y += uiElementVerticalGap));
        this.addRenderableWidget(initializeLightRadiusSlider(center + horizontalHalfCenterGap, y));
        y += uiElementVerticalGap;
        if (Waypoints.isAvailable()) {
            this.addCheckboxRow(initializeShowTrailWaypointsToggle(left, y));
            this.addCheckboxRow(initializeHideInterfaceToggle(center + horizontalHalfCenterGap, y));
        } else {
            this.addCheckboxRow(initializeHideInterfaceToggle(left, y));
        }

        if (Weathers.isAvailable() || DaylightCycles.isAvailable()) {
            this.addCheckboxRow(initializeDynamicEnvironmentToggle(center - UI_ELEMENT_WIDTH - horizontalHalfCenterGap, y += uiElementVerticalGap));
        }

        this.addRenderableWidget(initializeJournalButton(center - (UI_ELEMENT_WIDTH / 2), y + uiElementVerticalGap));

        ScreenLayout.centerVertically(this);
    }

    /**
     * Creates the dropdown for selecting which path to follow.
     *
     * @param center the x coordinate of the dropdown center
     * @param y      the y coordinate of the dropdown
     * @return the configured path selection dropdown
     */
    private @NotNull DropdownWidget<PathData> initializePathSelectionDropDown(int center, int y) {
        DropdownWidget<PathData> pathSelectionDropdown = DropdownWidget.<PathData>create()
                .setPosition(center, y)
                .setSize(UI_ELEMENT_WIDTH, UI_ELEMENT_HEIGHT)
                .setTitle(Component.translatable("westerospaths.client.configuration.screens.select_path_follow"))
                .setOptions(ChapterFilter.PLAYER.paths(WesterosPathsClient.CONFIG.getPaths(), PathData::getVisibleChapters))
                .setOptionDisplay(item ->
                {
                    if (item == null) return Component.literal("No Path");
                    return Component.literal(item.getName()).withStyle(Style.EMPTY.withColor(item.getPrimaryColor().asHex()));
                })
                .setSelected(WesterosPathsClient.CONFIG.getSelectedPath())
                .setOnSelect(path -> selectPath(path, ChapterFilter.PLAYER.chapters(path.getVisibleChapters()).stream()
                        .findFirst().orElseGet(path::getFirstVisibleChapter)))

                .build();
        pathSelectionDropdown.setTooltip(Tooltip.create(Component.translatable("westerospaths.client.configuration.screens.select_path_follow_tooltip")));
        return pathSelectionDropdown;
    }

    /**
     * Creates the dropdown for selecting which chapter to follow within the current path.
     *
     * @param x              the x coordinate of the complete chapter stepper
     * @param y              the y coordinate of the dropdown
     * @param currentPath    the path data for populating available chapters
     * @param currentChapter the currently selected chapter
     */
    private void initializeChapterSelectionDropDown(int x, int y, PathData currentPath, ChapterData currentChapter) {

        List<ChapterData> chapterData = currentPath != null ? new ArrayList<>(ChapterFilter.PLAYER.chapters(currentPath.getVisibleChapters())) : new ArrayList<>();

        DropdownWidget<ChapterData> dropdown = DropdownWidget.<ChapterData>create()
                .setPosition(x + 22, y)
                .setSize(UI_ELEMENT_WIDTH - 44, UI_ELEMENT_HEIGHT)
                .setTitle(Component.translatable("westerospaths.client.configuration.screens.select_chapter"))
                .setOptions(chapterData)
                .setOptionDisplay(item ->
                {
                    if (item == null)
                        return Component.translatable("westerospaths.client.configuration.screens.no_chapter");
                    return ChapterFilterWidgets.chapterLabel(item, ChapterFilter.PLAYER);
                })
                .setSelected(currentChapter)
                .setOnSelect(this::selectChapter)
                .build();

        ChapterStepper.build(this::addRenderableWidget, x, y, UI_ELEMENT_WIDTH,
                UI_ELEMENT_HEIGHT, dropdown,
                currentPath == null ? List.of() : ChapterFilter.PLAYER.chaptersInAllBooks(currentPath.getVisibleChapters()), this::selectChapter);
    }

    /**
     * Follows a path from one of its chapters and refreshes the menu.
     *
     * @param path    path to follow
     * @param chapter chapter to follow, or null for the default chapter
     */
    private void selectPath(PathData path, ChapterData chapter) {
        if (!path.getId().equalsIgnoreCase(selectedPathId)) {
            TrailRenderer.clearTrails();
        }

        selectedPathId = path.getId();
        Paths.setSelectedPath(selectedPathId);
        selectChapter(chapter);
    }

    /**
     * Applies a chapter selection from either the dropdown or an adjacent-chapter button.
     *
     * @param chapter selected chapter
     */
    private void selectChapter(ChapterData chapter) {
        selectedChapterId = chapter == null ? "default" : chapter.getId();

        WesterosPathsClient.lastVisitedTrailNodeData = null;
        Paths.gotoChapter(selectedChapterId, false);
        this.rebuildWidgets();
    }

    /**
     * Creates the button to teleport the player to the start of the current chapter.
     *
     * @param center the x coordinate of the button center
     * @param y      the y coordinate of the button
     * @return the configured return to chapter start button
     */
    private @NotNull Button initializeReturnToChapterStartButton(int center, int y) {

        Button returnChapterStartButton = new Button(
                center, y,
                UI_ELEMENT_WIDTH,
                UI_ELEMENT_HEIGHT,
                Component.literal(Component.translatable("westerospaths.client.configuration.screens.return_chapter_start").getString()),
                button ->
                {
                    this.onClose();
                    if (!selectedPathId.isEmpty() && !selectedChapterId.isEmpty()) {
                        ProximityRenderer.clear();
                        Paths.gotoChapter(selectedChapterId);
                    }
                },
                Supplier::get
        );
        returnChapterStartButton.setTooltip(Tooltip.create(Component.translatable("westerospaths.client.configuration.screens.return_chapter_start_tooltip")));

        return returnChapterStartButton;
    }

    /**
     * Creates the button to teleport the player to the start of the current path.
     *
     * @param center the x coordinate of the button center
     * @param y      the y coordinate of the button
     * @return the configured return to path button
     */
    private @NotNull Button initializeReturnToPathButton(int center, int y) {
        Button returnToPathButton = new Button(
                center, y,
                UI_ELEMENT_WIDTH,
                UI_ELEMENT_HEIGHT,
                Component.literal(Component.translatable("westerospaths.client.configuration.screens.return_path").getString()),
                button ->
                {
                    WesterosPathsClient.callingForTeleport = true;
                    TrailRenderer.clearTrails();
                    this.onClose();
                },
                Supplier::get
        );
        returnToPathButton.setTooltip(Tooltip.create(Component.translatable("westerospaths.client.configuration.screens.return_path_tooltip")));

        return returnToPathButton;
    }

    /**
     * Creates the label identifying the auto-walk key binding control.
     *
     * @param x the x coordinate of the label
     * @param y the y coordinate of the label
     * @return the configured auto-walk keybind label
     */
    private @NotNull TextWidget initializeAutoWalkKeybindLabel(int x, int y) {
        TextWidget label = TextWidget.create()
                .setX(x)
                .setY(y)
                .setWidth(UI_ELEMENT_WIDTH)
                .setHeight(UI_ELEMENT_HEIGHT)
                .setMessage(Component.translatable("westerospaths.client.configuration.screens.auto_walk_keybind"))
                .build();
        label.alignLeft();
        return label;
    }

    /**
     * Creates the button that opens the vanilla key binding configuration screen.
     *
     * @param x the x coordinate of the button
     * @param y the y coordinate of the button
     * @return the configured auto-walk keybind button
     */
    private @NotNull Button initializeAutoWalkKeybindButton(int x, int y) {
        Button button = Button.builder(
                        WesterosPathsClient.AUTO_WALK_KEY.getTranslatedKeyMessage(),
                        ignored -> this.minecraft.setScreen(new KeyBindsScreen(this, this.minecraft.options)))
                .bounds(x, y, UI_ELEMENT_WIDTH, UI_ELEMENT_HEIGHT)
                .build();
        button.setTooltip(Tooltip.create(Component.translatable("westerospaths.client.configuration.screens.auto_walk_keybind_tooltip")));
        return button;
    }

    /**
     * Creates the checkbox to toggle proximity message display.
     *
     * @param x the x coordinate of the checkbox
     * @param y the y coordinate of the checkbox
     * @return the configured proximity text toggle
     */
    private @NotNull CheckboxRow initializeProximityTextToggle(int x, int y) {

        return CheckboxRow.create()
                .setX(x)
                .setY(y)
                .setWidth(UI_ELEMENT_WIDTH)
                .setHeight(UI_ELEMENT_HEIGHT)
                .setText(Component.translatable("westerospaths.client.configuration.screens.proximity_text"))
                .setChecked(showProximityMessages)
                .setEnabled(true)
                .setOnChange(checked -> {
                    showProximityMessages = checked;
                    proximityTextSpeedSlider.active = checked;
                    Paths.showProximityMessages(showProximityMessages);
                    ProximityRenderer.clear();
                })
                .setTooltip(Component.translatable("westerospaths.client.configuration.screens.proximity_text_tooltip"))
                .build();
    }

    /**
     * Creates the toggle used to hide vanilla interface elements while holding the Pathfinder.
     *
     * @param x      the left edge of the checkbox row
     * @param y      the checkbox y coordinate
     * @return the configured hide-interface toggle
     */
    private @NotNull CheckboxRow initializeHideInterfaceToggle(int x, int y) {
        return CheckboxRow.create()
                .setX(x)
                .setY(y)
                .setWidth(UI_ELEMENT_WIDTH)
                .setHeight(UI_ELEMENT_HEIGHT)
                .setText(Component.translatable("westerospaths.client.configuration.screens.hide_interface"))
                .setChecked(hideInterface)
                .setEnabled(true)
                .setOnChange(checked -> {
                    hideInterface = checked;
                    Paths.hideInterface(hideInterface);
                })
                .setTooltip(Component.translatable("westerospaths.client.configuration.screens.hide_interface_tooltip"))
                .build();
    }

    /**
     * Creates the slider for adjusting proximity message display speed.
     *
     * @param center the x coordinate of the slider center
     * @param y      the y coordinate of the slider
     * @return the configured proximity text speed slider
     */
    private @NotNull AbstractSliderButton initializeProximityTextSpeedMultiplierSlider(int center, int y) {

        double proximityTextSpeedMultiplierPercent = (proximityTextSpeedMultiplier / AnimatedMessage.DEFAULT_PROXIMITY_TEXT_SPEED_MULTIPLIER) * 100.0;
        double proximityTextSpeedMultiplierClamped = Mth.clamp((proximityTextSpeedMultiplierPercent - 50.0) / 100.0, 0.0, 1.0);

        AbstractSliderButton sliderWidget = new AbstractSliderButton(
                center, y,
                UI_ELEMENT_WIDTH,
                UI_ELEMENT_HEIGHT,
                Component.literal(Component.translatable("westerospaths.client.configuration.screens.proximity_text_speed_multiplier").getString()),
                proximityTextSpeedMultiplierClamped
        ) {

            @Override
            protected void updateMessage() {
                int percent = (int) (50 + this.value * 100);
                this.setMessage(Component.literal(percent + "%"));
            }

            @Override
            protected void applyValue() {
                double percent = 50 + this.value * 100;
                Paths.setProximityMessagesSpeedMultiplier(AnimatedMessage.DEFAULT_PROXIMITY_TEXT_SPEED_MULTIPLIER * (percent / 100.0));
            }
        };
        sliderWidget.active = showProximityMessages;
        sliderWidget.setTooltip(Tooltip.create(Component.translatable("westerospaths.client.configuration.screens.proximity_text_speed_multiplier_tooltip")));
        return sliderWidget;
    }

    /**
     * Creates the checkbox to toggle chapter title display.
     *
     * @param x the x coordinate of the checkbox
     * @param y the y coordinate of the checkbox
     * @return the configured chapter title display toggle
     */
    private @NotNull CheckboxRow initializeChapterTitleDisplayToggle(int x, int y) {

        return CheckboxRow.create()
                .setX(x)
                .setY(y)
                .setWidth(UI_ELEMENT_WIDTH)
                .setHeight(UI_ELEMENT_HEIGHT)
                .setText(Component.translatable("westerospaths.client.configuration.screens.chapter_titles"))
                .setChecked(showChapterTitles)
                .setEnabled(true)
                .setOnChange(checked -> {
                    showChapterTitles = checked;
                    titleDisplaySpeedSlider.active = checked;
                    Paths.showChapterTitles(showChapterTitles);
                    ProximityRenderer.clear();
                })
                .setTooltip(Component.translatable("westerospaths.client.configuration.screens.chapter_titles_tooltip"))
                .build();
    }

    /**
     * Creates the slider for adjusting chapter title display duration.
     *
     * @param center the x coordinate of the slider center
     * @param y      the y coordinate of the slider
     * @return the configured title display speed slider
     */
    private @NotNull AbstractSliderButton initializeTitleDisplaySpeedSlider(int center, int y) {

        double titleFadeDelaySeconds = titleDisplaySpeed / 1000;
        double titleFadeDelayClamped = Mth.clamp((titleFadeDelaySeconds - 1.0) / 4.0, 0.0, 1.0);

        AbstractSliderButton sliderWidget = new AbstractSliderButton(
                center, y,
                UI_ELEMENT_WIDTH,
                UI_ELEMENT_HEIGHT,
                Component.literal(Component.translatable("westerospaths.client.configuration.screens.chapter_title_speed_delay").getString()),
                titleFadeDelayClamped
        ) {

            @Override
            protected void updateMessage() {
                var seconds = (int) (1.0 + this.value * 4.0);
                this.setMessage(Component.literal(seconds + "s"));
            }

            @Override
            protected void applyValue() {

                float seconds = (float) (1.0 + this.value * 4.0);
                Paths.setChapterTitleDisplaySpeed(seconds * 1000);
            }
        };

        sliderWidget.active = showChapterTitles;
        sliderWidget.setTooltip(Tooltip.create(Component.translatable("westerospaths.client.configuration.screens.chapter_title_speed_delay_tooltip")));
        return sliderWidget;
    }

    /**
     * Creates the slider used to adjust auto-walk speed.
     *
     * @param center the slider x coordinate
     * @param y      the slider y coordinate
     * @return the configured auto-walk speed slider
     */
    private @NotNull AbstractSliderButton initializeAutoWalkSpeedSlider(int center, int y) {

        double autoWalkPercent = (autoWalkSpeedFactor / AutoWalker.DEFAULT_AUTO_WALK_SPEED_FACTOR) * 100.0D;
        double autoWalkSpeedClamped = Mth.clamp((autoWalkPercent - 25.0D) / 150.0D, 0.0D, 1.0D);

        AbstractSliderButton sliderWidget = new AbstractSliderButton(
                center, y,
                UI_ELEMENT_WIDTH,
                UI_ELEMENT_HEIGHT,
                Component.literal(Component.translatable("westerospaths.client.configuration.screens.auto_walk_speed").getString()),
                autoWalkSpeedClamped
        ) {

            @Override
            protected void updateMessage() {
                int percent = (int) Math.round(25.0D + this.value * 150.0D);
                this.setMessage(Component.literal(percent + "%"));
            }

            @Override
            protected void applyValue() {
                double percent = 25.0D + this.value * 150.0D;
                Paths.setAutoWalkSpeedFactor(AutoWalker.DEFAULT_AUTO_WALK_SPEED_FACTOR * (percent / 100.0D));
            }
        };

        sliderWidget.setTooltip(Tooltip.create(Component.translatable("westerospaths.client.configuration.screens.auto_walk_speed_tooltip")));
        return sliderWidget;
    }

    /**
     * Creates the slider used to adjust the held Pathfinder light radius.
     *
     * @param center the slider x coordinate
     * @param y      the slider y coordinate
     * @return the configured Pathfinder light radius slider
     */
    private @NotNull AbstractSliderButton initializeLightRadiusSlider(int center, int y) {
        double initialValue = (double) pathfinderLightRadius / ClientConfig.MAX_PATHFINDER_LIGHT_RADIUS;

        AbstractSliderButton sliderWidget = new AbstractSliderButton(
                center, y,
                UI_ELEMENT_WIDTH,
                UI_ELEMENT_HEIGHT,
                Component.literal(Component.translatable("westerospaths.client.configuration.screens.light_radius").getString()),
                initialValue
        ) {
            @Override
            protected void updateMessage() {
                int radius = (int) Math.round(this.value * ClientConfig.MAX_PATHFINDER_LIGHT_RADIUS);
                this.setMessage(radius == 0
                        ? Component.translatable("westerospaths.client.configuration.screens.light_radius_off")
                        : Component.literal(Integer.toString(radius)));
            }

            @Override
            protected void applyValue() {
                int radius = (int) Math.round(this.value * ClientConfig.MAX_PATHFINDER_LIGHT_RADIUS);
                Paths.setPathfinderLightRadius(radius);
            }
        };

        sliderWidget.setTooltip(Tooltip.create(Component.translatable("westerospaths.client.configuration.screens.light_radius_tooltip")));
        return sliderWidget;
    }

    /**
     * Creates the checkbox to toggle trail waypoint display.
     *
     * @param x the x coordinate of the checkbox
     * @param y the y coordinate of the checkbox
     * @return the configured trail waypoint toggle
     */
    private @NotNull CheckboxRow initializeShowTrailWaypointsToggle(int x, int y) {

        return CheckboxRow.create()
                .setX(x)
                .setY(y)
                .setWidth(UI_ELEMENT_WIDTH)
                .setHeight(UI_ELEMENT_HEIGHT)
                .setText(Component.translatable("westerospaths.client.configuration.screens.trail_waypoints"))
                .setChecked(showTrailWaypoints)
                .setEnabled(true)
                .setOnChange(checked -> {
                    showTrailWaypoints = checked;
                    Paths.showTrailWaypoints(showTrailWaypoints);
                    ProximityRenderer.clear();
                })
                .setTooltip(Component.translatable("westerospaths.client.configuration.screens.trail_waypoints.tooltip"))
                .build();
    }

    /**
     * Creates the toggle used to opt into dynamic time and weather changes from trail markers.
     *
     * @param x the left edge of the checkbox row
     * @param y the checkbox y coordinate
     * @return the configured dynamic environment toggle
     */
    private @NotNull CheckboxRow initializeDynamicEnvironmentToggle(int x, int y) {

        return CheckboxRow.create()
                .setX(x)
                .setY(y)
                .setWidth(UI_ELEMENT_WIDTH * 2 + COLUMNS_SPACING)
                .setHeight(UI_ELEMENT_HEIGHT)
                .setText(Component.translatable("westerospaths.client.configuration.screens.dynamic_environment"))
                .setChecked(useDynamicEnvironment)
                .setEnabled(true)
                .setOnChange(checked -> {
                    useDynamicEnvironment = checked;
                    Paths.useDynamicEnvironment(useDynamicEnvironment);
                })
                .setTooltip(Component.translatable("westerospaths.client.configuration.screens.dynamic_environment_tooltip"))
                .build();
    }

    /**
     * Creates the button to open the proximity message journal.
     *
     * @param x the x coordinate of the button
     * @param y the y coordinate of the button
     * @return the configured journal button
     */
    private @NotNull Button initializeJournalButton(int x, int y) {

        Button journalButton = new Button(
                x, y,
                UI_ELEMENT_WIDTH,
                UI_ELEMENT_HEIGHT,
                Component.literal(Component.translatable("westerospaths.client.journal.screen.title").getString()),
                button ->
                {
                    this.onClose();
                    if (this.minecraft != null)
                        this.minecraft.setScreen(new JournalScreen());
                },
                Supplier::get
        );
        journalButton.setTooltip(Tooltip.create(Component.translatable("westerospaths.client.journal.screen.title.tooltip")));
        journalButton.active = !Journal.getEntries().isEmpty();

        return journalButton;
    }

}
