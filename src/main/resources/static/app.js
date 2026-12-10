
const API = "/api/banking";
let currentUser = null;

document.addEventListener("DOMContentLoaded", function () {


    const loginSection = document.getElementById("loginSection");
    const registerSection = document.getElementById("registerSection");
    const dashboardSection = document.getElementById("dashboardSection");
    const logoutButton = document.getElementById("logoutButton");
    const messageBox = document.getElementById("message");


    function showMessage(message, isError) {
        messageBox.textContent = message;

        if (isError) {
            messageBox.className = "message error";
        } else {
            messageBox.className = "message success";
        }
    }


    function clearMessage() {
        messageBox.textContent = "";
        messageBox.className = "message";
    }


    function showLogin() {
        document.body.classList.add("auth-page");
        loginSection.classList.remove("hidden");
        registerSection.classList.add("hidden");
        dashboardSection.classList.add("hidden");
        logoutButton.classList.add("hidden");
    }


    function showRegister() {
        document.body.classList.add("auth-page");
        loginSection.classList.add("hidden");
        registerSection.classList.remove("hidden");
        dashboardSection.classList.add("hidden");
        logoutButton.classList.add("hidden");
    }


    function showDashboard() {
        document.body.classList.remove("auth-page");
        loginSection.classList.add("hidden");
        registerSection.classList.add("hidden");
        dashboardSection.classList.remove("hidden");
        logoutButton.classList.remove("hidden");

        document.getElementById("userName").textContent =
            currentUser.fullName;

        document.getElementById("userId").textContent =
            currentUser.userId;

        document.getElementById("balance").textContent =
            Number(currentUser.balance).toFixed(2);

        loadTransactions();
    }


    async function sendRequest(url, method, body) {

        const options = { method: method, headers: {"Content-Type": "application/json" } };

        if (body) {
            options.body = JSON.stringify(body);
        }

        const response = await fetch(url, options);
        const responseText = await response.text();

        let data = {};

        if (responseText) {
            try {
                data = JSON.parse(responseText);
            } catch (error) {
                throw new Error("Unexpected response from server.");
            }
        }

        if (!response.ok) {
            throw new Error( data.message || "Request failed. Status: " + response.status );
        }

        return data;
    }


    document.getElementById("showRegister") .addEventListener("click", function (event) {
            event.preventDefault();
            clearMessage();
            showRegister();
        });


    document.getElementById("showLogin") .addEventListener("click", function (event) {
            event.preventDefault();
            clearMessage();
            showLogin();
        });


    document.getElementById("registerForm").addEventListener("submit", async function (event) {
             event.preventDefault();
            clearMessage();

            const user = { fullName: document.getElementById("registerName").value.trim(),
             email: document.getElementById("registerEmail").value.trim(),
             password: document.getElementById("registerPassword").value  };

            try {
                const result = await sendRequest( API + "/register", "POST", user  );

                document.getElementById("registerForm").reset();

                showLogin();

                alert("Registration successful! Your User ID is " +result.userId  );

            } catch (error) {
                showMessage(error.message, true);
            }
        });


    document.getElementById("loginForm") .addEventListener("submit", async function (event) {

            event.preventDefault();
            clearMessage();

            const login = { email: document.getElementById("loginEmail").value.trim(),
                password: document.getElementById("loginPassword").value };

            try {
                const user = await sendRequest( API + "/login", "POST", login );

                currentUser = user;

                document.getElementById("loginForm").reset();

                showDashboard();

                alert("Login successful!");

            } catch (error) {
                showMessage(error.message, true);
            }
        });


    async function updateBalance() {

        currentUser = await sendRequest( API + "/users/" + currentUser.userId,"GET"  );

        document.getElementById("balance").textContent = Number(currentUser.balance).toFixed(2);
    }


    async function loadTransactions() {

        const rows = document.getElementById("transactionRows");

        try { const transactions = await sendRequest( API + "/users/" + currentUser.userId + "/transactions", "GET");

            rows.innerHTML = "";

            if (transactions.length === 0) {
                rows.innerHTML = '<tr><td colspan="5" class="empty">No transactions yet.</td></tr>';
                return;
            }

            for (let i = 0; i < transactions.length; i++) {

                const transaction = transactions[i];
                let type = transaction.type;

                if (type === "DEPOSIT") {
                    type = "Deposit";
                } else if (type === "WITHDRAWAL") {
                    type = "Withdrawal";
                } else if (type === "TRANSFER_SENT") {
                    type = "Transfer sent";
                } else if (type === "TRANSFER_RECEIVED") {
                    type = "Transfer received";
                }

                const relatedUser = transaction.relatedUserId == null ? "-": transaction.relatedUserId;

                const row = document.createElement("tr");

                row.innerHTML = "<td>" + transaction.transactionId + "</td>" +
                    "<td>" + type + "</td>" + "<td>₹ " + Number(transaction.amount).toFixed(2) + "</td>" +
                    "<td>" + relatedUser + "</td>" + "<td>" + new Date(transaction.transactionDate).toLocaleString() +
                    "</td>";
                rows.appendChild(row);
            }

        } catch (error) {
            console.error("Transaction loading error:", error);
            rows.innerHTML =
                '<tr><td colspan="5" class="empty">Unable to load transaction history.</td></tr>';
        }
    }


    document.getElementById("depositForm") .addEventListener("submit", async function (event) {

            event.preventDefault();
            const amount = Number( document.getElementById("depositAmount").value );

            try {
                await sendRequest(API + "/deposit", "POST", {userId: currentUser.userId,amount: amount });

                document.getElementById("depositForm").reset();


                alert("Deposit successful!");


                await refreshDashboard();

            } catch (error) {
                showMessage(error.message, true);
            }
        });


    document.getElementById("withdrawForm") .addEventListener("submit", async function (event) {

            event.preventDefault();

            const amount = Number(document.getElementById("withdrawAmount").value );

            try {
                await sendRequest(API + "/withdraw", "POST", {userId: currentUser.userId, amount: amount});

                document.getElementById("withdrawForm").reset();


                alert("Withdrawal successful!");


                await refreshDashboard();

            } catch (error) {
                showMessage(error.message, true);
            }
        });


    document.getElementById("transferForm") .addEventListener("submit", async function (event) {

            event.preventDefault();

            const receiverId = Number(  document.getElementById("receiverId").value  );

            const amount = Number(document.getElementById("transferAmount").value   );

            try {
                await sendRequest(API + "/transfer", "POST", { fromUserId: currentUser.userId, toUserId: receiverId,
                    amount: amount});

                document.getElementById("transferForm").reset();

                alert("Money transferred successfully!");


                await refreshDashboard();

            } catch (error) {
                showMessage(error.message, true);
            }
        });


    async function refreshDashboard() {

        try {
            await updateBalance();
        } catch (error) {
            console.error("Balance update error:", error);
        }


        await loadTransactions();
    }


    document.getElementById("statementButton") .addEventListener("click", function () {

            window.location.href = API + "/users/" + currentUser.userId + "/statement";
        });


    logoutButton.addEventListener("click", function () {

        currentUser = null;

        showLogin();
        clearMessage();

        alert("You have logged out.");
    });


    showLogin();

});

