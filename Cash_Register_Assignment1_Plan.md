# Cash Register App (Assignment 1): How to Think Before Coding

I read the assignment PDF and your project. Right now it's the empty Compose template: `MainActivity.kt` plus `ui/theme/`. Here's a way to think it through before you write any code.

---

## 1. What you're building

Five screens connected by navigation:

```
Home (cash register) ──Manager──► Manager Panel ──History──► History List ──tap item──► History Detail
                                        │
                                        └──Restock──► Restock Screen
```

The data underneath is small:
- **Products**: name, quantity, price. These are changed by Buy and Restock.
- **Purchase history**: what was bought, how many, the total and the date. A new entry is added on each Buy.

---

## 2. What MVVM means here

The assignment's last slide matters most: the ViewModel manages UI state, the Repository holds the data in memory, and there's no database.

| Layer | Job | Comparison from Java/Python |
|---|---|---|
| **Model** | Plain data classes: `Product`, `Purchase` | A Java POJO or a Python `@dataclass`. Kotlin's `data class` does this in one line. |
| **Repository** | The single source of truth. It holds the product list and history list, and has functions like `buy(...)`, `restock(...)` and `getHistory()`. | A singleton service class or in-memory DAO. In Kotlin, an `object` is a built-in singleton. |
| **ViewModel** | Holds what the screen is showing right now: the selected product, the typed quantity, the total. It handles button presses, checks input, and calls the repository. | A controller or presenter. It survives screen rotation, which matters because the assignment requires portrait and landscape. |
| **View (Compose screens)** | Draws the UI from state and sends user actions to the ViewModel. It holds no logic. | A template that re-renders when its data changes. |

**The core rule:** data flows down and events flow up.

```
Screen ──(user taps "Buy")──► ViewModel.onBuyClicked()
                                  │  checks: product selected? quantity > 0? quantity <= stock?
                                  │  if invalid → sets an error message → screen shows a Toast
                                  ▼
                              Repository.buy(product, qty)  → lowers stock, adds a Purchase to history
                                  │
ViewModel updates its state (resets selection) ◄─┘
Screen redraws automatically because the state changed
```

If you trace every feature in the assignment through this loop, you'll know exactly where each piece of code belongs.

**Why the Repository matters:** the Restock screen changes quantities, and the assignment says you must see the updated list when you return to Home. That works because every screen reads from the same repository instance. If each screen kept its own copy of the list, the copies would drift apart.

---

## 3. Structure to design first (on paper)

**Packages** (folders under `com.example.cash_register`):

```
model/        Product, Purchase
data/         ProductRepository (holds products and history)
viewmodel/    HomeViewModel, RestockViewModel, HistoryViewModel
              (or one shared ViewModel; either is fine for this size)
ui/screens/   HomeScreen, ManagerScreen, HistoryScreen, HistoryDetailScreen, RestockScreen
navigation/   AppNavHost (the list of routes and how screens connect)
ui/theme/     (already exists)
MainActivity  only calls setContent { AppNavHost() }
```

**Answer these questions before you code:**
1. **What fields does each model need?** For `Purchase`: product name, quantity, total, date. Does it also need an id so the detail screen can find it?
2. **What does each screen's state hold?** For Home: product list, selected product (could be nothing), quantity text, total, error message.
3. **What events does each screen send?** For Home: `onProductSelected`, `onDigitPressed`, `onBuyClicked`, `onManagerClicked`.
4. **What are the routes?** For example `home`, `manager`, `history`, `history/{id}` and `restock`. The detail screen needs to know which purchase to show, so you'll pass an id or index in the route.
5. **What validation rules apply, and where do they live?** Put them in the ViewModel, never in the screen:
   - Buy with no product or no quantity → error
   - Quantity greater than stock → Toast
   - Restock OK with nothing selected or no quantity → Toast

---

## 4. Kotlin and Compose ideas to learn first

These are the ones you'll hit in this assignment:
- `val` vs `var`, nullable types (`Product?`), and `?.` / `?:`. "No product selected yet" is just `null`.
- `data class` and `.copy()`. State is usually replaced, not changed in place.
- `@Composable` functions, `Column`, `Row`, `LazyColumn` for the lists, and `Button`.
- `mutableStateOf` / `StateFlow`. These are what make the UI redraw when data changes.
- `NavController` / `NavHost` from `navigation-compose`, for moving between screens.
- `Toast.makeText(context, ...)`.

---

## 5. Build order: folders first, or let it grow?

**Neither extreme works well.** If you create every empty file up front, you end up guessing at code you don't understand yet. If you start by writing screens, logic leaks into the UI and you have to rewrite it later.

**Build one vertical slice at a time,** bottom-up within each slice, and run the app after every step:

1. **Setup.** Add the `navigation-compose` and `lifecycle-viewmodel-compose` dependencies and sync Gradle. Create the empty packages from section 3.
2. **Models and Repository.** Write `Product` and `Purchase`, then a repository with 3–4 hard-coded products. There's no UI yet, so this is quick.
3. **Home screen, UI only.** Build the layout with fake data: the three text fields, the product list, the number pad and the Buy button. Use the Preview pane to check it looks right.
4. **Home ViewModel.** Connect product selection, digit presses and the total calculation. Then add Buy, including the validation and Toasts. This is the core of the assignment.
5. **Navigation.** Add the NavHost and the Manager screen with its two buttons.
6. **Restock screen.** Build it, then confirm Home shows the new quantities when you go back. This tests that the shared repository works.
7. **History list, then History detail.** Build the list first, then the detail screen with route arguments and the Back button.
8. **Landscape.** Rotate the emulator. Make sure the state survives (it will if it lives in the ViewModel) and the layout still fits. You may need a different arrangement in landscape, such as the list beside the number pad.

The first two or three steps feel slow, but every screen after that follows the same pattern.

---

## 6. Common beginner traps

- Keeping the selected product or quantity in `remember { }` inside the screen means it's lost on rotation. Keep it in the ViewModel.
- Changing a list in place without telling Compose means the UI won't update. Use observable state.
- Each screen creating its own repository breaks the "updated list" requirement. Use one shared instance.
- Putting the `total = qty * price` calculation in the composable is logic in the View. Do it in the ViewModel.

---

A good next step: write out your `Product` and `Purchase` fields and the Home screen's state and events (section 3, questions 1–3). Send them to me and I'll check them before you start coding.

```
Column (whole screen, top to bottom) ┐
│                                     │
│  Pants                    ← Text    │  item 1
│  Qty: 3        Total: 62.97 ← Row   │  item 2 (two texts side by side)
│  ┌─────────────────────┐            │
│  │ product list        │ ← 3d       │  item 3
│  └─────────────────────┘            │
│  [1][2][3] ...          ← 3e        │  item 4
│  [     Buy     ]        ← 3f        │  item 5
└─────────────────────────────────────┘
```