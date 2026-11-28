# White Clean – Laundry Order Tracker

A beginner-friendly Java console application based on the Milestone 1 presentation.

## 1. What the program can do

### Owner account
- Create a laundry order.
- Search using an order ID or customer name.
- Change an order's status.
- View all ready orders and unpaid orders.
- Record a payment.
- Delete an order.
- View revenue received today.
- Add and remove staff accounts.

### Staff account
- Create a laundry order.
- Search using an order ID or customer name.
- Change an order's status.
- View ready and unpaid orders.
- Record a payment.

### Order information
Each order stores an ID, customer name, phone number, item count, service, status, total price, payment status and dates.

The PowerPoint specifies three numbered services but does not name them. This version uses **Washing**, **Dry Cleaning** and **Ironing** as example labels. You can change the labels in `createOrder()` and `getServiceName()`.

The total price is requested when an order is created so the owner-only daily revenue feature has an amount to calculate. This is an extra input beyond the fields listed on the Milestone 1 slide.

## 2. Demo login details

| Role | Username | Password |
|---|---|---|
| Owner | `owner` | `Owner123!` |
| Staff | `staff` | `Staff123!` |

These are demonstration accounts only. The program creates a separate random salt for each account and stores a PBKDF2-HMAC-SHA256 password hash in memory. It does not store the original password in the user record.

The program allows three login attempts. Failed login messages do not reveal whether the username or password was incorrect.

## 3. How to run on Windows

1. Install a JDK (Java Development Kit).
2. Put `LaundryOrderTracker.java` in a folder.
3. Open Command Prompt or the VS Code terminal in that folder.
4. Compile the program:

   ```bash
   javac LaundryOrderTracker.java
   ```

5. Run it:

   ```bash
   java LaundryOrderTracker
   ```

You can also double-click `run.bat` on Windows. It compiles and then starts the program.

## 4. Programming topics demonstrated

| Required topic | Where it appears | Simple explanation |
|---|---|---|
| Variables and data types | `Order`, `User`, and the variables at the top | `int` stores IDs and counts, `double` stores prices, `String` stores names, and `boolean` stores whether an order is paid. |
| Keyboard input (`Scanner`) | `input` at the top and the input helper methods | `Scanner` reads what the user types. |
| Input validation | `readNonEmpty()`, `readPhone()`, `readInt()`, `readPositiveAmount()` | The program checks that the input is valid before using it. |
| Selection (`if/else`) | `login()`, validation methods, payment and search methods | The program chooses what to do based on a condition. |
| Selection (`switch`) | Main menu and `updateOrderStatus()` | The program chooses an action from a numbered option. |
| Loops | Main menu, login attempts, search and array operations | `while` repeats menus and validation; `for` checks the arrays. |
| Methods | `createOrder()`, `searchOrders()`, `deleteOrder()`, etc. | Each method handles one job, making the code easier to read. |
| Recursion | `countOrdersRecursive()` | The method counts the current order, then calls itself for the next array position. It stops when it reaches the end of the orders. |
| Secure login | `login()`, `createUser()`, `hashPassword()` | Passwords are salted and hashed with PBKDF2-HMAC-SHA256. The owner and staff roles see different menus. |
| Safe error messages | Input validation and login | Invalid input shows a clear message instead of exposing a Java error or stack trace. |

## 5. How the recursion works

The recursive method is `countOrdersRecursive(index, filter)`.

- **Base case:** if `index` reaches `orderCount`, return `0`. There are no more orders to check.
- **Recursive step:** check the current order. Add `1` if it matches the selected filter, then call the same method with `index + 1`.
- Filter `1` counts ready orders. Filter `2` counts unpaid orders.

The rest of the application uses normal loops. Recursion is included only in this small counting task, so it is easy to demonstrate without making the main program harder to follow.

## 6. Suggested demonstration for the TA

Use the owner account first:

1. Log in with `owner` and `Owner123!`.
2. Select **1 – Create a new order**. Enter a name, an 11-digit phone number, an item count from 1 to 50, a service from 1 to 3, and a price.
3. Remember the generated order ID (the first ID is `1001`).
4. Select **2 – Search for an order** and search using the ID.
5. Select **3 – Update order status**, enter the ID and choose **3 – Ready**.
6. Select **4 – View ready and unpaid orders**. The order should appear in both lists because it is ready but not yet paid.
7. Select **5 – Record a payment** and enter the same ID.
8. Select **7 – View today's revenue**. The paid order's amount should be included.
9. Select **6 – Delete an order** to demonstrate owner-only deletion, or **8 – Add a staff account** to demonstrate account management.
10. Select **0 – Logout**. Log in with the staff account and show that the owner-only menu options are not displayed.

## 7. Important limitations to explain honestly

- The application uses arrays in memory. Orders and staff accounts reset when the program closes. A database or file-saving feature would be needed to keep them between sessions.
- The demonstration owner and staff credentials are written in the source code. Change them before any real deployment.
- Password hashes use PBKDF2-HMAC-SHA256 with random salts, but this is still a student console prototype, not a production identity system. Password characters are visible when typed through `Scanner`.
- The service names are example labels because the Milestone 1 presentation only specifies service options 1–3.
- The program asks for the total order price as an additional field to support the revenue calculation.
