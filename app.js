const issueForm = document.getElementById("issueForm");
const statusMessage = document.getElementById("statusMessage");
const issuesList = document.getElementById("issuesList");
const refreshBtn = document.getElementById("refreshBtn");
const loginInput = document.getElementById("loginInput");
const loginBtn = document.getElementById("loginBtn");
const currentUserDisplay = document.getElementById("currentUserDisplay");
const userBalanceDisplay = document.getElementById("userBalance");

let currentUser = "User123";

function showStatus(msg, type) {
    statusMessage.innerText = msg;
    statusMessage.className = type;
    statusMessage.style.display = "block";
}

// Fetch Balance
async function fetchBalance() {
    try {
        const res = await fetch(`/api/users/balance?address=${encodeURIComponent(currentUser)}`);
        if (res.ok) {
            const data = await res.json();
            userBalanceDisplay.innerText = data.balance;
        }
    } catch (e) {
        console.error("Could not fetch balance", e);
    }
}

// User Login Logic
loginBtn.addEventListener("click", () => {
    const newUser = loginInput.value.trim();
    if (newUser) {
        currentUser = newUser;
        currentUserDisplay.innerText = currentUser;
        fetchBalance();
        fetchIssues(); // Refresh the list to update verification button state
    }
});

// Fetch Issues
async function fetchIssues() {
    try {
        const res = await fetch(`/api/issues/all`);
        const reports = await res.json();
        
        issuesList.innerHTML = "";
        
        for (let r of reports) {
            const div = document.createElement("div");
            div.className = "issue-item";
            
            const badgeClass = r.isVerified ? "badge verified" : "badge unverified";
            const badgeText = r.isVerified ? "Verified" : "Pending Verification";
            
            let btnHtml = "";
            if (!r.isVerified) {
                if (r.reporterAddress === currentUser) {
                    btnHtml = `<p style="font-size:0.875rem; color:var(--text-muted); margin-top:0.5rem;">(You cannot verify your own report)</p>`;
                } else {
                    btnHtml = `<button class="verify-btn" onclick="verifyIssue(${r.id})">Verify Issue</button>`;
                }
            }

            div.innerHTML = `
                <h3>Issue #${r.id}</h3>
                <p><strong>Reporter:</strong> ${r.reporterAddress}</p>
                <p><strong>Description:</strong> ${r.description}</p>
                <p><strong>AI Analysis:</strong> ${r.imageAnalysis}</p>
                <span class="${badgeClass}">${badgeText}</span>
                <br>
                ${btnHtml}
            `;
            issuesList.appendChild(div);
        }
    } catch (err) {
        console.error(err);
    }
}

// Submit Report
issueForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    
    const description = document.getElementById("description").value;
    
    showStatus("Processing payment and AI analysis...", "info");

    try {
        const res = await fetch(`/api/issues/submit`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
                userAddress: currentUser,
                description: description
            })
        });

        const data = await res.json();
        if (!res.ok) throw new Error(data.message || "Backend error");

        showStatus(`Success! AI Analysis: ${data.ai_analysis}`, "success");
        issueForm.reset();
        
        // Refresh UI
        fetchBalance(); 
        fetchIssues(); 

    } catch (err) {
        console.error(err);
        showStatus(err.message || "Transaction failed.", "error");
    }
});

// Verify Issue
window.verifyIssue = async function(id) {
    try {
        const res = await fetch(`/api/issues/verify`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ 
                id: id,
                verifierAddress: currentUser
            })
        });
        
        const data = await res.json();
        if (!res.ok) throw new Error(data.message || "Verification failed.");

        alert("Verified successfully!");
        fetchIssues();
        fetchBalance(); // Fetch to see if balance changed (mostly applies to the reporter, but good to refresh)
    } catch (err) {
        console.error(err);
        alert("Verification failed: " + err.message);
    }
};

refreshBtn.addEventListener("click", fetchIssues);

// Init
fetchBalance();
fetchIssues();
