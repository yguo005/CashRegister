# Home Screen: How HomeScreen and HomeViewModel Work Together

## 1. How HomeScreen and HomeViewModel are connected

They're connected in exactly **two directions**:

```
┌──────────────────────── HomeViewModel.kt ────────────────────────┐
│  uiState  (selectedProduct, quantityText, total, errorMessage)   │
│  onProductSelected()  onDigitPressed()  onBuyClicked()  ...      │
└───────────────┬──────────────────────────────▲───────────────────┘
   ① STATE DOWN │ viewModel.uiState            │ ② EVENTS UP
   (data to     │ viewModel.products           │ viewModel::onBuyClicked ...
    show)       ▼                              │ (functions to call)
┌──────────────────────── HomeScreen.kt ───────────────────────────┐
│  HomeScreen()   ← the ONLY place that touches the ViewModel      │
│        │ turns state into Strings, passes functions along        │
│        ▼                                                         │
│  HomeContent()  ← draws; calls onXxx(...) when tapped            │
└──────────────────────────────────────────────────────────────────┘
```

The physical link is one line in `HomeScreen`:

```kotlin
viewModel: HomeViewModel = viewModel()
```

After that, `HomeScreen` **reads** from `viewModel.uiState` and **hands over** `viewModel::onXxx` functions. That's the whole connection.

**One tap, end to end:**

```
User taps "3"
→ HomeContent: Button onClick → onDigitPressed(3)
→ that is viewModel::onDigitPressed, so HomeViewModel.onDigitPressed(3) runs
→ uiState = uiState.copy(quantityText = "3", total = 62.97)
→ mutableStateOf notices the change → Compose re-runs HomeScreen
→ HomeScreen reads the new state → HomeContent(quantityText = "3", ...)
→ screen shows "Qty: 3"
```

---

## 2. What each code block does

### HomeViewModel.kt: the "brain"

| Block | Job |
|---|---|
| `data class HomeUiState(...)` | **Blueprint** of everything the screen shows |
| `val products = ProductRepository.products` | Exposes the repository's live list to the screen |
| `var uiState by mutableStateOf(...)` + `private set` | **Memory**: the current state, readable by the screen, changeable only here |
| `onProductSelected(product)` | **Event**: save the selection and recalculate the total |
| `onDigitPressed(digit)` | **Event**: append the digit and check stock (the "more than stock" Toast rule) |
| `onBuyClicked()` | **Event**: validate, call `ProductRepository.buy`, reset |
| `onErrorShown()` | **Event**: the screen reports "Toast shown", so the error is cleared |
| `showError()`, `computeTotal()` | **Private helpers**: internal logic the screen never calls |

### HomeScreen.kt: the "face"

| Block | Job |
|---|---|
| `HomeScreen(...)` **(stateful)** | **The adapter**: gets the ViewModel and connects it to the UI |
| ↳ `val state = viewModel.uiState` | Reads the current state |
| ↳ `LocalContext.current` + `LaunchedEffect { Toast }` | Shows Toasts. This needs a `Context`, which only the UI has |
| ↳ `HomeContent(...)` call | Converts state to display text (`?: "Select a product"`, `"%.2f"`) and passes the event functions |
| `HomeContent(...)` **(stateless)** | **Pure drawing**: texts, list, number pad and Buy, laid out with Column and Row |
| ↳ `.clickable { onProductSelected(product) }`, `onClick = ...` | Reports taps upward. It doesn't decide anything |
| `HomeContentPreview()` | Fake data for the Preview pane |

---

## 3. The overall structure (MVVM)

```
model/Product, Purchase        WHAT the data looks like        (shapes)
        ▲
data/ProductRepository         WHERE the app's data lives      (shared by all screens)
        ▲
viewmodel/HomeViewModel        WHAT HAPPENS on each action     (rules, per-screen state)
        ▲
ui/screens/HomeScreen          HOW it looks                    (drawing, Toast)
        ▲
MainActivity                   STARTS it                       (just calls HomeScreen)
```

Each layer only knows about the layer below it. The Repository doesn't know about the ViewModel, and the ViewModel doesn't know about Compose layouts.

---

## 4. How to decide which file a piece of code goes in

Ask these questions in order. The first "yes" decides.

| Question | Goes in | Example from your code |
|---|---|---|
| Is it a **shape of data** (fields only)? | `model/` | `Product(name, quantity, price)` |
| Must it be **shared across screens** or kept after leaving a screen? | `data/` Repository | product stock, purchase history, `buy()`, `restock()` |
| Is it a **decision, rule, or calculation**? | ViewModel | "qty > stock → error", `total = qty × price`, reset after Buy |
| Is it something a screen must **remember between taps** or through rotation? | ViewModel (`uiState`) | selected product, typed quantity |
| Does it need **Android UI things**: `Context`, Toast, navigation? | `HomeScreen` (stateful) | `Toast.makeText`, `LocalContext` |
| Is it about **appearance**: layout, colours, text formatting? | `HomeContent` (stateless) | `Column`, `LazyColumn`, `"$%.2f"` |

**Quick tests:**

- *Is there an `if` that checks the user's input?* → ViewModel.
- *Would another screen need this data?* → Repository. For example, Restock changes stock that Home displays.
- *Can I describe it without mentioning pixels or buttons?* → not the UI.
- *Does it say how something looks?* → UI.

**A borderline case:** `"%.2f".format(state.total)` is in `HomeScreen`, not the ViewModel. Formatting a number for display is an appearance choice, while *calculating* the total is a rule, so that stays in the ViewModel.

---

## 5. Reusing the pattern for the remaining screens

| Screen | ViewModel holds | Repository call |
|---|---|---|
| Restock (Step 6) | selected product, typed amount | `restock()` |
| History (Step 7) | (just reads the list) | `history`, `getPurchase(id)` |
