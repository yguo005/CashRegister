# The Full Trip of One Purchase Id

```
Tap purchase #2 in HistoryContent
→ onPurchaseClicked(2)
→ AppNavHost: navController.navigate("history/2")
→ matches "history/{purchaseId}" → purchaseId = 2
→ HistoryDetailScreen(purchaseId = 2)
→ viewModel.getPurchase(2) → Purchase(2, "Hats", ...)
→ HistoryDetailContent shows Hats' details and date
```

---

## Where each step happens

| Step | File | Code |
|---|---|---|
| 1. Row is tapped | `HistoryScreen.kt` (`HistoryContent`) | `.clickable { onPurchaseClicked(purchase.id) }` |
| 2. Id goes up to the NavHost | `AppNavHost.kt` | `onPurchaseClicked = { id -> navController.navigate(Routes.historyDetail(id)) }` |
| 3. Real route is built | `Routes.kt` | `fun historyDetail(id: Int) = "history/$id"` → `"history/2"` |
| 4. Route matches the pattern | `AppNavHost.kt` | `route = Routes.HISTORY_DETAIL` (`"history/{purchaseId}"`) |
| 5. Id is read back out | `AppNavHost.kt` | `backStackEntry.arguments?.getInt("purchaseId") ?: 0` |
| 6. Detail screen receives it | `HistoryDetailScreen.kt` | `HistoryDetailScreen(purchaseId = id, ...)` |
| 7. Purchase is looked up | `HistoryViewModel.kt` → `ProductRepository.kt` | `getPurchase(id)` → `_history.find { purchase -> purchase.id == id }` |
| 8. Details are drawn | `HistoryDetailScreen.kt` (`HistoryDetailContent`) | `Text("Date: ${purchase.date.format(dateFormatter)}")` |

---

## Key ideas

- **Only the id travels, not the whole `Purchase`.** Routes are Strings, and a number fits easily into `"history/2"`. The detail screen uses the id to look the purchase up again.
- **Pattern vs real route:**
  - `"history/{purchaseId}"` is the pattern, used when **registering** the screen in the NavHost.
  - `"history/2"` is a real route, used when **navigating**.
- **`navArgument("purchaseId") { type = NavType.IntType }`** tells Navigation that `{purchaseId}` is an Int, so `getInt(...)` can read it.
- **Back:** `navController.popBackStack()` removes the detail screen from the back stack, so you return to the History list.
