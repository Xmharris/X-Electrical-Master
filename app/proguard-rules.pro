# NEC X-PLORER Release ProGuard / R8 Rules
# Preserves Firestore models, Firebase SDK reflection, and readable crash stack traces.

# Preserve stack trace line numbers with anonymized source file names
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve generic signatures, enclosing methods, and runtime annotations
# required by Cloud Firestore, Firebase AI Logic, and Kotlin coroutines
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,AnnotationDefault

# Honor AndroidX @Keep annotations on Firestore models and members
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Preserve all Firestore data model classes, constructors, fields, and getters/setters
-keep class com.example.data.firebase.UserProfile { *; }
-keep class com.example.data.firebase.QuizAttempt { *; }
-keep class com.example.data.firebase.FlashcardProgress { *; }
-keep class com.example.data.firebase.CodeBookmark { *; }
-keep class com.example.data.firebase.FeedbackReport { *; }
-keep class com.example.data.firebase.ExamGoal { *; }
-keep class com.example.data.firebase.MasteryLevel { *; }
-keep class com.example.data.firebase.ExamMode { *; }
-keep class com.example.data.firebase.FeedbackCategory { *; }

# Keep Firestore annotation-bearing fields and methods from being stripped
-keepclassmembers class com.example.data.firebase.** {
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
    @com.google.firebase.firestore.PropertyName *;
}
