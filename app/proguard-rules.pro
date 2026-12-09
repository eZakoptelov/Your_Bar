# Gson reflects the JSON fields used by Navigation Compose. Preserve the names and generic signature.
-keepattributes Signature
-keep class com.example.yourbar.cart.domain.CartItem { *; }
-keep class com.example.yourbar.budget.domain.calculator.models.DripTraySpec { *; }

# Room finds its generated implementation by name.
-keep class com.example.yourbar.core.data.local.AppDatabase { *; }
-keep class com.example.yourbar.core.data.local.AppDatabase_Impl { *; }
