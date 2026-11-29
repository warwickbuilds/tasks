# kotlinx-serialization, Room and Glance ship their own keep rules.

# Keep each home-screen widget its own class. Glance tells widgets apart by class name, and
# R8 merging TodayWidget and TaskWidget made the Task widget redraw as the Today list.
-keep class * extends androidx.glance.appwidget.GlanceAppWidget
