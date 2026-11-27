# How a Product Row Tap Reaches the ViewModel

In this line, `onProductSelected` is a **parameter of the screen function you're inside**: `HomeContent` in one file, `RestockContent` in the other. It's passed in from above. `product` comes from the `items` loop.

```kotlin
fun RestockContent(
    products: List<Product>,
    ...
    onProductSelected: (Product) -> Unit,     // ← HERE: defined as a parameter
    ...
) {
    ...
    items(products) { product ->              // ← "product" created here
        ProductRow(product = product, onClicked = { onProductSelected(product) })
        //                                          ^^^^^^^^^^^^^^^^^  ^^^^^^^
        //                                          the parameter      this row's product
    }
}
```

---

## Where its value comes from

Follow it back up one level. The stateful screen fills it in:

```kotlin
// RestockScreen (and HomeScreen, the same way)
RestockContent(
    ...
    onProductSelected = viewModel::onProductSelected,   // ← the actual function
)
```

So inside `RestockContent`, `onProductSelected(product)` **actually runs `viewModel.onProductSelected(product)`**.

---

## The whole chain, top to bottom

```
RestockViewModel.onProductSelected(product)          ← the real code lives here
        ▲  handed over as viewModel::onProductSelected
RestockScreen
        ▲  becomes the parameter onProductSelected
RestockContent
        ▲  wrapped in a lambda { onProductSelected(product) }
ProductRow(onClicked = ...)
        ▲  .clickable { onClicked() }
User taps the "Hats" row
```

What happens on a tap, going upward:

1. The user taps the Hats row → `ProductRow` runs `onClicked()`
2. `onClicked` is `{ onProductSelected(product) }`, where `product` is Hats
3. `onProductSelected` is `viewModel::onProductSelected`
4. → `RestockViewModel.onProductSelected(Hats)` runs and sets `selectedProduct = Hats`

---

## Why wrap it in `{ }` instead of passing it directly?

The types don't match:

```kotlin
onClicked: () -> Unit                  // ProductRow wants: no arguments
onProductSelected: (Product) -> Unit   // you have: needs a Product
```

`ProductRow` just says "I was tapped". It doesn't pass a product back. The lambda `{ onProductSelected(product) }` bridges that gap: it takes no arguments, and it **already knows** which product to send because it was created inside the loop for that particular row.

So each row gets its own small lambda:

```
Pants row   → onClicked = { onProductSelected(Pants) }
Jackets row → onClicked = { onProductSelected(Jackets) }
Hats row    → onClicked = { onProductSelected(Hats) }
```
