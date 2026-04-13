# WELTIC Motorcycle Shop System  
## (Manual Instructions)

**Authors:** [Your full name here]  
**Co-authors (if any):** [Names here]  
**Course / Program:** [e.g., BSIT – section]

---

**Page 1 of 16**

---

## Introduction

The **WELTIC Motorcycle Shop System** is a desktop application for managing a motorcycle dealership. It is built with **Java (Swing)** and stores data in a **SQLite** database file named `motorcycle_shop.db` under the project’s `database` folder.

The program helps **administrators** maintain inventory, record sales, approve customer purchases, and manage user accounts. It helps **customers (registered users)** browse available models, place purchase requests with payment details, view receipts, and maintain their profile and password.

By keeping inventory, sales, and user data in one database, the shop reduces paperwork and keeps stock and approval status easier to track.

---

**Page 2 of 16**

---

## Significance

The system supports day-to-day motorcycle shop operations: catalog display, stock quantities, sales history, and account approval workflow. Passwords are stored using hashing (not plain text), which improves basic security.

### Benefactors

1. **Customers (users)**  
   - Can register and, once **Active**, log in, browse the catalog, and submit purchases.  
   - Can view **My Receipts** and open receipt details.  
   - Can edit profile information and change password.

2. **Shop staff / administrators**  
   - Can add, edit, and remove inventory items and adjust quantities.  
   - Can record walk-in or counter sales from inventory (quick sell flow).  
   - Can review **sold** records, including **Pending** customer purchases, and **approve** them when appropriate.

3. **Shop owners / managers**  
   - Gain a clearer view of inventory (`motor_inventory`) and completed or pending sales (`motor_sold`).  
   - Can control who is **admin** or **user** and whether accounts are **Pending** or **Active** through the user management screen.

---

**Page 3 of 16**

---

## Technical notes (short)

- **Runtime:** Java (JVM).  
- **Database:** SQLite; JDBC driver `sqlite-jdbc` must be on the classpath.  
- **Typical entry screen:** `LoginPage` (login and link to registration).  
- **Data file:** `database/motorcycle_shop.db` (created/updated when the app runs).

`[Photo placeholder: project folder showing database/motorcycle_shop.db.]`

---

**Page 4 of 16**

---

## How to use the program

### A. First launch — login and registration

**a. Registration (new customer)**  
1. On the **Login** window, open **Register** (as designed on your screen).  
2. Enter **username**, **email**, **full name**, and **password**. All fields are required.  
3. If the username or email already exists, the system shows a warning and you must choose different values.  
4. On success, new accounts are saved with status **Pending** until an administrator sets them to **Active**.

**b. Login**  
1. Enter **username** and **password**, then use **Login**.  
2. If either field is empty, the system asks you to fill them in.  
3. Wrong credentials show **Invalid username or password.**  
4. Non-admin users with status **Pending** cannot log in until the message about admin approval no longer applies (admin must set **Active**).  
5. After a successful login:  
   - **admin** → opens the **admin dashboard** (`DashboardP`).  
   - **user** → opens the **customer home** (`UserHome`) with the motorcycle shop interface.

`[Photo placeholder: login screen.]`

---

**Page 5 of 16**

---

### B. Administrator — main dashboard (`DashboardP`)

After login as **admin**, the **WELTIC MOTORCYCLE** dashboard shows navigation areas (labels may still reflect older wording in the UI, but behavior is as follows):

| Area you click | What it opens |
|----------------|----------------|
| **Motorcycle / inventory style tile** | **Motorcycle** internal page — manage `motor_inventory` (add, edit, remove, sell quantity). |
| **Bookings / sales style tile** | **SoldMotor** internal page — list and manage `motor_sold` (add/edit/remove, approve pending). |
| **Settings style tile** | **AdminPage** — user list, search by user ID, add/edit/delete users, roles, and status. |
| **Logout** | Ends session and returns to **Login**. |

`[Photo placeholder: admin dashboard with side tiles.]`

---

**Page 6 of 16**

---

### C. Administrator — **Motorcycle** (inventory)

The table shows columns such as **ID**, **Motor**, **Category**, **Price**, **Pieces Left**, **Image**, **Specs**, **Color choices** (as configured in the database).

**1. Search**  
- Type in the search box to filter motors by **name** (partial match). Clear the box to show all again.

**2. Add motor**  
a. Click **Add** (add transportation / add motor panel).  
b. Fill in the dialog: motor name, category, price line, quantity, optional image path, color choices, and specifications as prompted.  
c. Confirm to insert the new row into inventory.

**3. Edit motor**  
a. Select one row in the table.  
b. Click **Edit**.  
c. Update the fields in the dialog and confirm.

**4. Remove motor**  
a. Select a row.  
b. Click **Remove** and confirm.  
c. The motor is deleted from inventory.

**5. Sell motor (from inventory — immediate stock decrease)**  
a. Select a motor with **Pieces Left** greater than zero.  
b. Click the **Sell** action.  
c. Enter **quantity to sell** (must be between 1 and pieces left).  
d. On success, quantity decreases and a row is added to **motor_sold** as **Approved** (walk-in style sale).

`[Photo placeholder: inventory table and action buttons.]`

---

**Page 7 of 16**

---

### D. Administrator — **SoldMotor** (sold motorcycles / approvals)

The table lists sold records: motor name, quantity, date, payment fields, buyer, and **approval status**.

**1. Search**  
- Use the search field to filter the list by text (e.g., motor name).

**2. Add / record sale**  
a. Use **Add** or **Sell** (depending on label) to open the sale dialog.  
b. Choose a motor that still has stock (quantity greater than zero) in inventory.  
c. Enter buyer and payment details as prompted.  
d. Saving creates a **Pending** purchase until approved (where that flow applies).

**3. Approve purchase**  
a. Select a row whose status is **Pending**.  
b. Click **Approve** and confirm.  
c. Status becomes **Approved**; inventory quantity is reduced accordingly for that sale.

**4. Edit / Remove**  
- **Edit:** change motor name, quantity, or date on the selected row.  
- **Remove:** delete the selected sold record after confirmation.

`[Photo placeholder: SoldMotor page with table.]`

---

**Page 8 of 16**

---

### E. Administrator — **AdminPage** (users)

Columns include **ID**, **Username**, **Email**, **Name**, **Role** (`user` or `admin`), **Status** (**Pending** / **Active**).

**1. Search by user ID**  
- Type a numeric ID in the search box to filter; non-numeric or empty shows all (or resets filter per program behavior).

**2. Add user**  
a. Click **Add user**.  
b. Enter username, email, name, password, role, and status.  
c. Duplicate username or email is rejected with a message.

**3. Edit user**  
a. Select a row.  
b. Click **Edit user**.  
c. Update fields; new password is optional (leave blank to keep current).

**4. Delete user**  
a. Select a row.  
b. Confirm deletion.

**5. Logout**  
- From this internal page, logout returns to the **Login** screen.

`[Photo placeholder: user management table.]`

---

**Page 9 of 16**

---

### F. Customer — **UserHome** and **UsermotorSettings**

When a normal **user** logs in, the **UserHome** window opens and loads **UsermotorSettings** for that user’s ID.

**1. Browse catalog**  
- Available motors (stock quantity greater than zero) appear as cards with category, name, price line, stock count, and image if configured.

**2. View details and buy**  
a. Click a catalog card.  
b. A dialog shows details (image, specs, etc.).  
c. Use the purchase / checkout controls to enter quantity, payment type, payment channel, and confirm as the dialogs instruct.  
d. The system checks stock; if quantity is invalid or too high, it shows a warning.  
e. On success, a **Pending** row can be created in **motor_sold** for admin approval (per current logic).

**3. View receipts**  
a. Use **View Receipts** (or equivalent panel).  
b. Select a receipt row to open detail (receipt dialog).  
c. If there are no receipts yet, the system informs you.

**4. Profile and security**  
- Edit profile: username, email, name (with duplicate checks).  
- Change password: current password, new password, confirmation.

**5. Logout**  
- Returns to **Login**.

`[Photo placeholder: customer catalog scroll area.]`

---

**Page 10 of 16**

---

## Common messages (what they mean)

- **Please enter username and password.** — Empty login fields.  
- **Invalid username or password.** — Credentials do not match the database.  
- **Your account is pending approval by the admin…** — User status is not **Active**.  
- **Registration successful! Your account is pending admin approval…** — Self-registration completed; wait for admin.  
- **Please select a motor / sale / user…** — You must click a table row before that action.  
- **Quantity must be at least 1** / **Not enough quantity in inventory** — Purchase or sell quantity rules failed.

---

**Page 11 of 16**

---

## Database overview (conceptual)

Data is stored in SQLite. Important tables include:

| Table | Role |
|-------|------|
| **users** | Accounts: login, hashed password, role, status. |
| **motor_inventory** | Catalog: name, category, price label, quantity, image path, specs, colors. |
| **motor_sold** | Sales records: motor, quantity, date, payment info, buyer link, approval status. |
| **bookings** | Legacy/secondary transaction data still referenced in parts of the app (e.g., some receipt/history views). |
| **routes** | Legacy structure; may coexist in the same database file. |

`[Photo placeholder: optional ER diagram or table list you draw yourself.]`

---

**Page 12 of 16**

---

## Backup and files

- To back up shop data, copy **`database/motorcycle_shop.db`** while the application is closed (or use a safe SQLite backup method).  
- Catalog photos are usually referenced as paths such as `/Images/...` inside the project resources.

---

**Page 13 of 16**

---

## Troubleshooting (short)

1. **Cannot log in after registering** — Ask an admin to open **AdminPage**, find your user, and set **Status** to **Active**.  
2. **Database error on startup** — Ensure the SQLite JDBC library is included in the project libraries and that the app has permission to create/write the `database` folder.  
3. **Images missing in catalog** — Check **image_path** in inventory or place files under `src/Images` and rebuild so resources are on the classpath.

---

**Page 14 of 16**

---

## Roles summary

| Role | Main screens |
|------|----------------|
| **admin** | Dashboard → Motorcycle, SoldMotor, AdminPage; full inventory and user control. |
| **user** | UserHome → catalog, purchase, receipts, profile, password. |

---

**Page 15 of 16**

---

## Flowchart

`[Photo placeholder: paste your system flowchart here — start at Login, branch to Register / Admin / User, then major screens.]`

---

**Page 16 of 16**

---

## Document control

- **Version:** 1.0  
- **Prepared for:** WELTIC Motorcycle Shop course / capstone project  
- **Screenshots:** All `[Photo placeholder: …]` lines are intentional; replace them with your own figures when you export to PDF or Word.

_End of manual._
