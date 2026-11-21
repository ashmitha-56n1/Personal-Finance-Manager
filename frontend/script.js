// Personal Finance Manager - Screen Navigation

const navigationButtons = document.querySelectorAll(".nav-link");
const screens = document.querySelectorAll(".screen");

navigationButtons.forEach((button) => {
    button.addEventListener("click", () => {

        // Remove active state from all buttons
        navigationButtons.forEach((nav) => {
            nav.classList.remove("active");
        });

        // Hide all screens
        screens.forEach((screen) => {
            screen.classList.remove("active");
        });

        // Activate selected button
        button.classList.add("active");

        // Show selected screen
        const screenId = button.dataset.screen;
        const selectedScreen = document.getElementById(screenId);

        if (selectedScreen) {
            selectedScreen.classList.add("active");
        }
    });
});
// Personal Finance Manager - Backend API

const API_URL = "http://localhost:8080/api/transactions";

console.log("Personal Finance Manager API is connected!");
// Test backend connection

fetchTransactions().then((transactions) => {
    console.log("Total transactions:", transactions.length);
});
// Fetch all transactions from the backend

async function fetchTransactions() {

    try {

        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Failed to fetch transactions");
        }

        const transactions = await response.json();

        console.log("Transactions retrieved successfully:", transactions);

        return transactions;

    } catch (error) {

        console.error("Error fetching transactions:", error);

        return [];

    }
}
// Save a new transaction to the backend

const transactionForm = document.getElementById("transaction-form");

transactionForm.addEventListener("submit", async (event) => {

    event.preventDefault();

    const transaction = {
        transactionType: document.getElementById("transaction-type").value,
        amount: document.getElementById("amount").value,
        category: document.getElementById("category").value,
        transactionDate: document.getElementById("transaction-date").value,
        description: document.getElementById("description").value
    };

    try {

        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(transaction)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Unable to save transaction");
        }

        alert("Transaction saved successfully!");

        transactionForm.reset();
        await updateDashboard();
        await displayRecentTransactions();
        await displayTransactions();
        await updateBudgetOverview();
        await updateReports();

        console.log("Saved transaction:", transaction);

    } catch (error) {

        console.error("Error saving transaction:", error);

        alert("Transaction could not be saved. Please try again.");

    }

});
// Display transactions in Transaction History

async function displayTransactions() {

    const transactions = await fetchTransactions();

    const transactionList = document.getElementById("transaction-list");

    if (!transactionList) return;

    transactionList.innerHTML = "";

    transactions.forEach((transaction) => {

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${transaction.transactionDate}</td>
            <td>${transaction.category}</td>
            <td>${transaction.description || "-"}</td>
            <td>${transaction.transactionType}</td>
            <td>₹${Number(transaction.amount).toFixed(2)}</td>
            <td>
                <button class="delete-button"
                        onclick="deleteTransaction(${transaction.id})">
                    Delete
                </button>
            </td>
        `;

        transactionList.appendChild(row);

    });

}
// Load transactions when Transaction History is opened

navigationButtons.forEach((button) => {

    button.addEventListener("click", () => {

        if (button.dataset.screen === "history") {
            displayTransactions();
        }

    });

});
// Delete a transaction from the backend

async function deleteTransaction(id) {

    const confirmDelete = confirm(
        "Are you sure you want to delete this transaction?"
    );

    if (!confirmDelete) return;

    try {

        const response = await fetch(`${API_URL}/${id}`, {
            method: "DELETE"
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Unable to delete transaction");
        }

        alert("Transaction deleted successfully!");

        displayTransactions();
        await updateDashboard();
        await displayRecentTransactions();
        await updateBudgetOverview();
        await updateReports();

    } catch (error) {

        console.error("Error deleting transaction:", error);

        alert("Could not delete transaction. Please try again.");

    }
}
// Search transactions by category or description

const searchInput = document.getElementById("search-transaction");

if (searchInput) {

    searchInput.addEventListener("input", async () => {

        const searchText = searchInput.value.toLowerCase();

        const transactions = await fetchTransactions();

        const filteredTransactions = transactions.filter((transaction) => {

            return (
                transaction.category.toLowerCase().includes(searchText) ||
                transaction.description.toLowerCase().includes(searchText) ||
                transaction.transactionType.toLowerCase().includes(searchText)
            );

        });

        const transactionList = document.getElementById("transaction-list");

        transactionList.innerHTML = "";

        filteredTransactions.forEach((transaction) => {

            const row = document.createElement("tr");

            row.innerHTML = `
                <td>${transaction.transactionDate}</td>
                <td>${transaction.category}</td>
                <td>${transaction.description || "-"}</td>
                <td>${transaction.transactionType}</td>
                <td>₹${Number(transaction.amount).toFixed(2)}</td>
                <td>
                    <button class="delete-button"
                            onclick="deleteTransaction(${transaction.id})">
                        Delete
                    </button>
                </td>
            `;

            transactionList.appendChild(row);

        });

    });

}
// Update Dashboard using database transactions

async function updateDashboard() {

    const transactions = await fetchTransactions();

    let totalIncome = 0;
    let totalExpenses = 0;

    transactions.forEach((transaction) => {

        const amount = Number(transaction.amount);

        if (transaction.transactionType === "INCOME") {
            totalIncome += amount;
        } else if (transaction.transactionType === "EXPENSE") {
            totalExpenses += amount;
        }

    });

    const balance = totalIncome - totalExpenses;

    document.getElementById("total-income").textContent =
        "₹" + totalIncome.toFixed(2);

    document.getElementById("total-expenses").textContent =
        "₹" + totalExpenses.toFixed(2);

    document.getElementById("total-balance").textContent =
        "₹" + balance.toFixed(2);

    document.getElementById("total-savings").textContent =
        "₹" + balance.toFixed(2);

}
// Load Dashboard when opened

navigationButtons.forEach((button) => {

    button.addEventListener("click", () => {

        if (button.dataset.screen === "dashboard") {
            updateDashboard();
        }

    });

});
// Load Dashboard when website opens
updateDashboard();
// Display recent transactions on Dashboard

async function displayRecentTransactions() {

    const transactions = await fetchTransactions();

    const recentBody = document.getElementById("recent-transactions-body");

    if (!recentBody) return;

    recentBody.innerHTML = "";

    const recentTransactions = transactions.slice(0, 5);

    if (recentTransactions.length === 0) {
        recentBody.innerHTML =
            '<tr><td colspan="5">No transactions yet.</td></tr>';
        return;
    }

    recentTransactions.forEach((transaction) => {

        const row = document.createElement("tr");

        row.innerHTML = `
            <td>${transaction.transactionDate}</td>
            <td>${transaction.description || "-"}</td>
            <td>${transaction.category}</td>
            <td>${transaction.transactionType}</td>
            <td>₹${Number(transaction.amount).toFixed(2)}</td>
        `;

        recentBody.appendChild(row);

    });

}
// Load recent transactions when Dashboard opens

navigationButtons.forEach((button) => {

    button.addEventListener("click", () => {

        if (button.dataset.screen === "dashboard") {
            displayRecentTransactions();
        }

    });

});
// Load Budget Overview when Budget Planner opens
navigationButtons.forEach((button) => {
    button.addEventListener("click", () => {
        if (button.dataset.screen === "budget") {
            updateBudgetOverview();
        }
    });
});
// Load Reports when Reports screen opens
navigationButtons.forEach((button) => {
    button.addEventListener("click", () => {
        if (button.dataset.screen === "reports") {
            updateReports();
        }
    });
});

// Load recent transactions when website opens
displayRecentTransactions();
//Budget API URL
const BUDGET_API_URL="http:localhost:8080/api/budget";
// Save monthly budget

const budgetForm = document.getElementById("budget-form");

budgetForm.addEventListener("submit", async (event) => {

    event.preventDefault();

    const budgetAmount = document.getElementById(
        "monthly-budget-input"
    ).value;

    const currentMonth = new Date().toISOString().slice(0, 7);

    const budget = {
        budgetMonth: currentMonth,
        budgetAmount: budgetAmount
    };

    try {

        const response = await fetch(BUDGET_API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(budget)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Unable to save budget");
        }

        alert("Monthly budget saved successfully!");

        await updateBudgetOverview();

    } catch (error) {

        console.error("Error saving budget:", error);

        alert("Could not save budget. Please try again.");

    }

});
// Update Budget Overview

async function updateBudgetOverview() {

    const currentMonth = new Date().toISOString().slice(0, 7);

    try {

        // Get saved monthly budget
        const budgetResponse = await fetch(
            `${BUDGET_API_URL}?month=${currentMonth}`
        );

        const budgetData = await budgetResponse.json();

        const monthlyBudget = Number(budgetData.budgetAmount || 0);

        // Get all transactions
        const transactions = await fetchTransactions();

        // Calculate current month's expenses
        let totalSpent = 0;

        transactions.forEach((transaction) => {

            if (
                transaction.transactionType === "EXPENSE" &&
                transaction.transactionDate.startsWith(currentMonth)
            ) {
                totalSpent += Number(transaction.amount);
            }

        });

        const remainingBudget = monthlyBudget - totalSpent;

        const percentageUsed = monthlyBudget > 0
            ? (totalSpent / monthlyBudget) * 100
            : 0;

        // Update Budget Overview on the screen
        document.getElementById("budget-limit").textContent =
            "₹" + monthlyBudget.toFixed(2);

        document.getElementById("budget-spent").textContent =
            "₹" + totalSpent.toFixed(2);

        document.getElementById("budget-remaining").textContent =
            "₹" + remainingBudget.toFixed(2);

        document.getElementById("budget-percentage").textContent =
            percentageUsed.toFixed(1) + "%";

    } catch (error) {

        console.error("Error updating budget overview:", error);

    }
}
// Update Reports and Analytics

async function updateReports() {

    const transactions = await fetchTransactions();

    let totalIncome = 0;
    let totalExpenses = 0;

    transactions.forEach((transaction) => {

        const amount = Number(transaction.amount);

        if (transaction.transactionType === "INCOME") {
            totalIncome += amount;
        } else if (transaction.transactionType === "EXPENSE") {
            totalExpenses += amount;
        }

    });

    const netSavings = totalIncome - totalExpenses;
    // Generate Income vs Expenses chart

const maxAmount = Math.max(totalIncome, totalExpenses, 1);

document.getElementById("income-expense-chart").innerHTML = `
    <div class="chart-item">
        <div class="chart-label">
            <span>💰 Income</span>
            <span>₹${totalIncome.toFixed(2)}</span>
        </div>
        <div class="chart-track">
            <div class="chart-fill income-fill"
                 style="width: ${(totalIncome / maxAmount) * 100}%">
            </div>
        </div>
    </div>

    <div class="chart-item">
        <div class="chart-label">
            <span>💸 Expenses</span>
            <span>₹${totalExpenses.toFixed(2)}</span>
        </div>
        <div class="chart-track">
            <div class="chart-fill expense-fill"
                 style="width: ${(totalExpenses / maxAmount) * 100}%">
            </div>
        </div>
    </div>
`;
// Calculate expenses category-wise

const categoryTotals = {};

transactions.forEach((transaction) => {

    if (transaction.transactionType === "EXPENSE") {

        const category = transaction.category;
        const amount = Number(transaction.amount);

        categoryTotals[category] =
            (categoryTotals[category] || 0) + amount;

    }

});

const categoryChart =
    document.getElementById("category-expense-chart");

const categories = Object.entries(categoryTotals);

if (categories.length === 0) {

    categoryChart.innerHTML =
        "<p>No expense records available yet.</p>";

} else {

    const maxCategoryAmount = Math.max(
        ...categories.map(([category, amount]) => amount)
    );

    categoryChart.innerHTML = categories.map(
        ([category, amount]) => `

        <div class="chart-item">

            <div class="chart-label">
                <span>${category}</span>
                <span>₹${amount.toFixed(2)}</span>
            </div>

            <div class="chart-track">
                <div class="chart-fill category-fill"
                     style="width: ${(amount / maxCategoryAmount) * 100}%">
                </div>
            </div>

        </div>

    `).join("");

}

    document.getElementById("report-income").textContent =
        "₹" + totalIncome.toFixed(2);

    document.getElementById("report-expenses").textContent =
        "₹" + totalExpenses.toFixed(2);

    document.getElementById("report-savings").textContent =
        "₹" + netSavings.toFixed(2);
}
// Personal Finance Manager - Profile Settings

const saveProfileButton = document.getElementById("save-profile");

saveProfileButton.addEventListener("click", () => {

    const name = document.getElementById("profile-name").value.trim();
    const email = document.getElementById("profile-email").value.trim();

    if (!name || !email) {
        alert("Please enter both your name and email address.");
        return;
    }

    const profile = {
        name: name,
        email: email
    };

    localStorage.setItem(
        "personalFinanceProfile",
        JSON.stringify(profile)
    );

    alert("Profile saved successfully!");

});

// Load saved profile when website opens

const savedProfile = JSON.parse(
    localStorage.getItem("personalFinanceProfile") || "null"
);

if (savedProfile) {

    document.getElementById("profile-name").value =
        savedProfile.name;

    document.getElementById("profile-email").value =
        savedProfile.email;

}
// Personal Finance Manager - Application Preferences

const currencySetting = document.getElementById("currency-setting");
const dateFormatSetting = document.getElementById("date-format");

// Save preferences
function savePreferences() {

    const preferences = {
        currency: currencySetting.value,
        dateFormat: dateFormatSetting.value
    };

    localStorage.setItem(
        "personalFinancePreferences",
        JSON.stringify(preferences)
    );

    alert("Preferences saved successfully!");
}

// Load saved preferences
const savedPreferences = JSON.parse(
    localStorage.getItem("personalFinancePreferences") || "null"
);

if (savedPreferences) {

    currencySetting.value = savedPreferences.currency;
    dateFormatSetting.value = savedPreferences.dateFormat;

}

// Save when preferences change
currencySetting.addEventListener("change", savePreferences);
dateFormatSetting.addEventListener("change", savePreferences);