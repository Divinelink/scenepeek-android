package com.divinelink.feature.onboarding.manager

import com.divinelink.core.commons.platform.Platform
import com.divinelink.core.commons.platform.currentPlatform
import com.divinelink.core.model.UIText
import com.divinelink.core.model.onboarding.IntroSection
import com.divinelink.core.model.onboarding.OnboardingAction
import com.divinelink.core.model.resources.Res
import com.divinelink.core.model.resources.core_model_ic_tmdb
import com.divinelink.core.ui.UiDrawable
import com.divinelink.core.ui.UiString
import com.divinelink.core.ui.resources.changelog
import com.divinelink.core.ui.resources.core_ui_ic_jellyseerr
import com.divinelink.feature.onboarding.resources.feature_onboarding_jellyseerr_page_description
import com.divinelink.feature.onboarding.resources.feature_onboarding_jellyseerr_page_title
import com.divinelink.feature.onboarding.resources.feature_onboarding_link_handling_page_description
import com.divinelink.feature.onboarding.resources.feature_onboarding_link_handling_page_title
import com.divinelink.feature.onboarding.resources.feature_onboarding_tmdb_page_description
import com.divinelink.feature.onboarding.resources.feature_onboarding_tmdb_page_title
import com.divinelink.feature.onboarding.resources.feature_onboarding_v29_discover_filters
import com.divinelink.feature.onboarding.resources.feature_onboarding_v29_discover_rating_filter
import com.divinelink.feature.onboarding.resources.feature_onboarding_v29_favorite_status_lists
import com.divinelink.feature.onboarding.resources.feature_onboarding_v29_grid_view
import com.divinelink.feature.onboarding.resources.feature_onboarding_v30_convert_app_to_multiplatform
import com.divinelink.feature.onboarding.resources.feature_onboarding_v30_display_fullscreen_posters
import com.divinelink.feature.onboarding.resources.feature_onboarding_v30_external_ratings
import com.divinelink.feature.onboarding.resources.feature_onboarding_v30_fix_encryption
import com.divinelink.feature.onboarding.resources.feature_onboarding_v30_fix_jellyfin_auth_with_empty_passwords
import com.divinelink.feature.onboarding.resources.feature_onboarding_v32_add_custom_color_option
import com.divinelink.feature.onboarding.resources.feature_onboarding_v32_add_detailed_csrf_warning
import com.divinelink.feature.onboarding.resources.feature_onboarding_v32_add_detailed_error_messages_for_seerr
import com.divinelink.feature.onboarding.resources.feature_onboarding_v32_improve_search
import com.divinelink.feature.onboarding.resources.feature_onboarding_v32_show_year_on_search
import com.divinelink.feature.onboarding.resources.feature_onboarding_v33_fix_duplicate_ids_crash
import com.divinelink.feature.onboarding.resources.feature_onboarding_v33_redesign_home_screen
import com.divinelink.feature.onboarding.resources.feature_onboarding_v33_update_favorites
import com.divinelink.feature.onboarding.resources.feature_onboarding_v34_add_discover_sorting_option
import com.divinelink.feature.onboarding.resources.feature_onboarding_v34_add_discover_year_filter
import com.divinelink.feature.onboarding.resources.feature_onboarding_v34_user_data_empty_state
import com.divinelink.feature.onboarding.resources.feature_onboarding_v35_add_email_support_field
import com.divinelink.feature.onboarding.resources.feature_onboarding_welcome_page_description
import com.divinelink.feature.onboarding.resources.feature_onboarding_welcome_page_title
import com.divinelink.feature.onboarding.resources.v36_season_and_episode_details_screen
import com.divinelink.feature.onboarding.resources.v37_clickable_genres_and_keywords
import com.divinelink.feature.onboarding.resources.v37_detail_keywords
import com.divinelink.feature.onboarding.resources.v37_discover_by_keyword
import com.divinelink.feature.onboarding.resources.v37_movies_collection
import com.divinelink.feature.onboarding.resources.v38_discover_filter_issue
import com.divinelink.feature.onboarding.resources.v38_discover_sorting
import com.divinelink.feature.onboarding.resources.v38_localize_dates
import com.divinelink.feature.onboarding.resources.v38_streaming_providers
import com.divinelink.feature.onboarding.resources.v40_fix_tabs_overlapping_on_details
import com.divinelink.feature.onboarding.resources.v41_add_share_menu_options
import com.divinelink.feature.onboarding.resources.v41_add_version_checker
import com.divinelink.feature.onboarding.resources.v44_add_missing_www_subdomain_on_share_urls
import com.divinelink.feature.onboarding.resources.v44_fix_version_checker
import com.divinelink.feature.onboarding.resources.v46_improve_ui_for_large_screens
import com.divinelink.feature.onboarding.resources.v47_contribution_setting_sections
import com.divinelink.feature.onboarding.resources.v47_discover_fetch_only_with_different_filters
import com.divinelink.feature.onboarding.resources.v47_movie_release_dates
import com.divinelink.feature.onboarding.resources.v48_fix_discover_sorting_options
import com.divinelink.feature.onboarding.resources.v48_fix_tmdb_auth_issue
import com.divinelink.feature.onboarding.resources.v49_add_custom_remote_config
import com.divinelink.feature.onboarding.resources.v50_app_language
import com.divinelink.feature.onboarding.resources.v50_metadata_language
import com.divinelink.feature.onboarding.resources.v51_add_rating_label_popup
import com.divinelink.feature.onboarding.resources.v51_add_tmdb_favorites_tab
import com.divinelink.feature.onboarding.resources.v52_awards_feature
import com.divinelink.feature.onboarding.resources.v52_italian_language
import com.divinelink.feature.onboarding.resources.v54_add_support_to_save_people
import com.divinelink.feature.onboarding.resources.v54_estonian_french_language
import com.divinelink.feature.onboarding.resources.v54_rename_collections_to_saved
import com.divinelink.feature.onboarding.resources.v55_discover_filters_search_in_app_language
import com.divinelink.feature.onboarding.resources.v55_enhance_movie_crew_credits
import com.divinelink.feature.onboarding.resources.v55_search_history
import com.divinelink.feature.onboarding.resources.v55_share_review_option
import com.divinelink.feature.onboarding.resources.v56_add_company_discover_filter
import com.divinelink.feature.onboarding.resources.v56_add_sorting_options_on_lists
import com.divinelink.feature.onboarding.resources.v56_make_companies_clickable
import com.divinelink.feature.onboarding.resources.v58_allow_home_customization
import com.divinelink.feature.onboarding.resources.v58_allow_plex_authorization
import com.divinelink.feature.onboarding.resources.v58_seerr_recent_requests
import com.divinelink.feature.onboarding.resources.v58_wikipedia_link
import com.divinelink.feature.onboarding.resources.v59_add_changelog_button
import com.divinelink.feature.onboarding.resources.v59_add_delete_account_option
import com.divinelink.feature.onboarding.resources.v59_fix_seerr_home_actions
import com.divinelink.feature.onboarding.resources.v59_handle_letterboxd_urls
import com.divinelink.feature.onboarding.resources.v60_add_backup_and_restore
import com.divinelink.feature.onboarding.resources.v60_add_content_ratings
import com.divinelink.feature.onboarding.resources.v60_add_next_up_section
import com.divinelink.feature.onboarding.resources.v60_add_show_tracking
import com.divinelink.feature.onboarding.resources.v60_ios_dark_themed_icon
import com.divinelink.feature.onboarding.resources.v60_redesign_media_action_menu
import com.divinelink.feature.onboarding.resources.v61_fixed_issue_with_material3
import com.divinelink.feature.onboarding.resources.v64_automatic_backups
import com.divinelink.feature.onboarding.resources.v64_content_rating_filter
import com.divinelink.feature.onboarding.resources.v64_enhance_library_export
import com.divinelink.feature.onboarding.resources.v64_episode_detail_modal
import com.divinelink.feature.onboarding.resources.v64_filters_on_media_sections
import com.divinelink.feature.onboarding.resources.v64_watch_history
import com.divinelink.feature.onboarding.resources.v67_fix_crash_upcoming
import com.divinelink.feature.onboarding.resources.v67_fix_inaccurate_remaining_days
import com.divinelink.feature.onboarding.resources.v67_rate_episode
import com.divinelink.feature.onboarding.resources.v69_nearby_devices_permission
import com.divinelink.feature.onboarding.resources.v69_next_up_sorting_options
import com.divinelink.feature.onboarding.resources.v69_rate_with_half_steps
import com.divinelink.feature.onboarding.resources.v69_seerr_report_issues
import com.divinelink.feature.onboarding.resources.v69_spanish_translations
import com.divinelink.feature.onboarding.resources.v72_improve_auth
import com.divinelink.feature.onboarding.resources.v72_network_proxy_setting
import com.divinelink.feature.onboarding.resources.Res as R

object IntroSections {

  val jellyseerr = IntroSection.Feature(
    title = UIText.ResourceText(R.string.feature_onboarding_jellyseerr_page_title),
    description = UIText.ResourceText(R.string.feature_onboarding_jellyseerr_page_description),
    image = UiDrawable.core_ui_ic_jellyseerr,
    action = OnboardingAction.NavigateToJellyseerrLogin(isComplete = false),
  )

  val tmdb = IntroSection.Feature(
    title = UIText.ResourceText(R.string.feature_onboarding_tmdb_page_title),
    description = UIText.ResourceText(R.string.feature_onboarding_tmdb_page_description),
    image = Res.drawable.core_model_ic_tmdb,
    action = OnboardingAction.NavigateToTMDBLogin(isComplete = false),
  )

  val linkHandling = IntroSection.Feature(
    title = UIText.ResourceText(R.string.feature_onboarding_link_handling_page_title),
    description = UIText.ResourceText(R.string.feature_onboarding_link_handling_page_description),
    action = OnboardingAction.NavigateToLinkHandling,
  )

  val onboardingSections = buildList {
    add(
      IntroSection.Header(
        title = UIText.ResourceText(R.string.feature_onboarding_welcome_page_title),
        description = UIText.ResourceText(R.string.feature_onboarding_welcome_page_description),
      ),
    )
    add(IntroSection.Spacer)
    add(IntroSection.SecondaryHeader.Features)
    add(tmdb)
    add(jellyseerr)
    if (currentPlatform == Platform.Android) {
      add(linkHandling)
    }
    add(IntroSection.GetStartedButton)
  }

  val v29 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.21.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v29_grid_view)),
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v29_discover_rating_filter)),
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v29_favorite_status_lists)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v29_discover_filters)),
  )

  val v30 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.22.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(
      UIText.ResourceText(R.string.feature_onboarding_v30_convert_app_to_multiplatform),
    ),
    IntroSection.Text(
      UIText.ResourceText(R.string.feature_onboarding_v30_display_fullscreen_posters),
    ),
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v30_external_ratings)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(
      UIText.ResourceText(R.string.feature_onboarding_v30_fix_jellyfin_auth_with_empty_passwords),
    ),
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v30_fix_encryption)),
  )

  val v32 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.23.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v32_improve_search)),
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v32_add_custom_color_option)),
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v32_show_year_on_search)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(
      UIText.ResourceText(R.string.feature_onboarding_v32_add_detailed_error_messages_for_seerr),
    ),
    IntroSection.Text(
      UIText.ResourceText(R.string.feature_onboarding_v32_add_detailed_csrf_warning),
    ),
  )

  val v33 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.24.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v33_redesign_home_screen)),
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v33_update_favorites)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v33_fix_duplicate_ids_crash)),
  )

  val v34 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.25.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(
      UIText.ResourceText(R.string.feature_onboarding_v34_add_discover_year_filter),
    ),
    IntroSection.Text(
      UIText.ResourceText(R.string.feature_onboarding_v34_add_discover_sorting_option),
    ),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.feature_onboarding_v34_user_data_empty_state)),
  )

  val v35 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.25.1"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(
      UIText.ResourceText(R.string.feature_onboarding_v35_add_email_support_field),
    ),
  )

  val v36 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.26.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v36_season_and_episode_details_screen)),
  )

  val v37 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.27.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v37_movies_collection)),
    IntroSection.Text(UIText.ResourceText(R.string.v37_discover_by_keyword)),
    IntroSection.Text(UIText.ResourceText(R.string.v37_detail_keywords)),
    IntroSection.Text(UIText.ResourceText(R.string.v37_clickable_genres_and_keywords)),
  )

  val v39 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.28.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v38_streaming_providers)),
    IntroSection.Text(UIText.ResourceText(R.string.v38_discover_sorting)),
    IntroSection.Text(UIText.ResourceText(R.string.v38_localize_dates)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v38_discover_filter_issue)),
  )

  val v40 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.28.1"),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v40_fix_tabs_overlapping_on_details)),
  )

  val v41 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.29.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v41_add_version_checker)),
    IntroSection.Text(UIText.ResourceText(R.string.v41_add_share_menu_options)),
  )

  val v44 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.29.3"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v44_add_missing_www_subdomain_on_share_urls)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v44_fix_version_checker)),
  )

  val v46 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.30.0"),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v46_improve_ui_for_large_screens)),
  )

  val v47 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.31.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v47_movie_release_dates)),
    IntroSection.Text(UIText.ResourceText(R.string.v47_contribution_setting_sections)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v47_discover_fetch_only_with_different_filters)),
  )

  val v48 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.31.1"),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v48_fix_tmdb_auth_issue)),
    IntroSection.Text(UIText.ResourceText(R.string.v48_fix_discover_sorting_options)),
  )

  val v49 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.31.2"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v49_add_custom_remote_config)),
  )

  val v50 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.32.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v50_app_language)),
    IntroSection.Text(UIText.ResourceText(R.string.v50_metadata_language)),
  )

  val v51 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.33.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v51_add_rating_label_popup)),
    IntroSection.Text(UIText.ResourceText(R.string.v51_add_tmdb_favorites_tab)),
  )

  val v53 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.34.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v52_awards_feature)),
    IntroSection.Text(UIText.ResourceText(R.string.v52_italian_language)),
  )

  val v54 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.35.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v54_rename_collections_to_saved)),
    IntroSection.Text(UIText.ResourceText(R.string.v54_add_support_to_save_people)),
    IntroSection.Text(UIText.ResourceText(R.string.v54_estonian_french_language)),
  )

  val v55 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.36.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v55_share_review_option)),
    IntroSection.Text(UIText.ResourceText(R.string.v55_enhance_movie_crew_credits)),
    IntroSection.Text(UIText.ResourceText(R.string.v55_discover_filters_search_in_app_language)),
    IntroSection.Text(UIText.ResourceText(R.string.v55_search_history)),
  )

  val v56 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.37.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v56_add_sorting_options_on_lists)),
    IntroSection.Text(UIText.ResourceText(R.string.v56_add_company_discover_filter)),
    IntroSection.SecondaryHeader.Features,
    IntroSection.Text(UIText.ResourceText(R.string.v56_make_companies_clickable)),
  )

  val v58 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.38.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v58_allow_home_customization)),
    IntroSection.Text(UIText.ResourceText(R.string.v58_wikipedia_link)),
    IntroSection.Text(UIText.ResourceText(R.string.v58_seerr_recent_requests)),
    IntroSection.Text(UIText.ResourceText(R.string.v58_allow_plex_authorization)),
  )

  val v59 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.38.1"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v59_handle_letterboxd_urls)),
    IntroSection.Text(UIText.ResourceText(R.string.v59_add_changelog_button)),
    IntroSection.Text(UIText.ResourceText(R.string.v59_add_delete_account_option)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v59_fix_seerr_home_actions)),
  )

  val v60 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.39.0"),
    IntroSection.SecondaryHeader.Features,
    IntroSection.Text(UIText.ResourceText(R.string.v60_add_show_tracking)),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v60_add_next_up_section)),
    IntroSection.Text(UIText.ResourceText(R.string.v60_add_backup_and_restore)),
    IntroSection.Text(UIText.ResourceText(R.string.v60_add_content_ratings)),
    IntroSection.Text(UIText.ResourceText(R.string.v60_ios_dark_themed_icon)),
    IntroSection.Text(UIText.ResourceText(R.string.v60_redesign_media_action_menu)),
  )

  val v61 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.39.1"),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v61_fixed_issue_with_material3)),
  )

  val v64 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.40.2"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v64_watch_history)),
    IntroSection.Text(UIText.ResourceText(R.string.v64_enhance_library_export)),
    IntroSection.Text(UIText.ResourceText(R.string.v64_episode_detail_modal)),
    IntroSection.Text(UIText.ResourceText(R.string.v64_filters_on_media_sections)),
    IntroSection.Text(UIText.ResourceText(R.string.v64_content_rating_filter)),
    IntroSection.SecondaryHeader.Features,
    IntroSection.Text(UIText.ResourceText(R.string.v64_automatic_backups)),
  )

  val v67 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.41.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v67_rate_episode)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v67_fix_inaccurate_remaining_days)),
    IntroSection.Text(UIText.ResourceText(R.string.v67_fix_crash_upcoming)),
  )

  val v69 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.42.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v69_next_up_sorting_options)),
    IntroSection.Text(UIText.ResourceText(R.string.v69_rate_with_half_steps)),
    IntroSection.Text(UIText.ResourceText(R.string.v69_nearby_devices_permission)),
    IntroSection.Text(UIText.ResourceText(R.string.v69_seerr_report_issues)),
    IntroSection.Text(UIText.ResourceText(R.string.v69_spanish_translations)),
  )

  val v72 = listOf(
    IntroSection.Header(UIText.ResourceText(UiString.changelog)),
    IntroSection.WhatsNew("v0.43.0"),
    IntroSection.SecondaryHeader.Added,
    IntroSection.Text(UIText.ResourceText(R.string.v72_network_proxy_setting)),
    IntroSection.SecondaryHeader.Fixed,
    IntroSection.Text(UIText.ResourceText(R.string.v72_improve_auth)),
  )

  /**
   * A map of changelog sections keyed by version code.
   */
  val changelogSections = mapOf(
    29 to v29,
    30 to v30,
    32 to v32,
    33 to v33,
    34 to v34,
    35 to v35,
    36 to v36,
    37 to v37,
    39 to v39,
    40 to v40,
    41 to v41,
    44 to v44,
    46 to v46,
    47 to v47,
    48 to v48,
    49 to v49,
    50 to v50,
    51 to v51,
    53 to v53,
    54 to v54,
    55 to v55,
    56 to v56,
    58 to v58,
    59 to v59,
    60 to v60,
    61 to v61,
    64 to v64,
    67 to v67,
    69 to v69,
    72 to v72,
  )
}
