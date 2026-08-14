const API_BASE = "http://localhost:8080/employee-leave-hub/api";


/* =========================================================
   AUTHENTICATION
   ========================================================= */

const currentUserData =
    sessionStorage.getItem("currentUser");

if (!currentUserData) {
    window.location.href = "login.html";
}

const currentUser =
    JSON.parse(currentUserData);

if (currentUser.role !== "DEPT_RESP") {
    window.location.href = "index.html";
}

const MANAGER_ID =
    currentUser.emplId;


/* =========================================================
   HTML ELEMENTS
   ========================================================= */

const managerRequestsTableBody =
    document.getElementById(
        "managerRequestsTableBody"
    );

const managerPendingCount =
    document.getElementById(
        "managerPendingCount"
    );

const managerName =
    document.getElementById(
        "managerName"
    );

const logoutButton =
    document.getElementById(
        "logoutButton"
    );


/* =========================================================
   CACHE
   ========================================================= */

let employeesCache = [];
let leaveTypesCache = [];


/* =========================================================
   LOAD MANAGER
   ========================================================= */

async function loadManager() {

    try {

        const response =
            await fetch(
                `${API_BASE}/employees`
            );

        if (!response.ok) {
            throw new Error(
                "Nu s-au putut încărca angajații."
            );
        }

        employeesCache =
            await response.json();

        const manager =
            employeesCache.find(
                employee =>
                    employee.emplId ===
                    MANAGER_ID
            );

        if (manager) {

            managerName.textContent =
                manager.name;

        } else {

            managerName.textContent =
                currentUser.name;
        }

    } catch (error) {

        console.error(error);

        managerName.textContent =
            currentUser.name;
    }
}


/* =========================================================
   LOAD LEAVE TYPES
   ========================================================= */

async function loadLeaveTypes() {

    try {

        const response =
            await fetch(
                `${API_BASE}/leave-types`
            );

        if (!response.ok) {
            throw new Error(
                "Nu s-au putut încărca tipurile de concediu."
            );
        }

        leaveTypesCache =
            await response.json();

    } catch (error) {

        console.error(error);
    }
}


/* =========================================================
   LOAD PENDING REQUESTS
   ========================================================= */

async function loadPendingRequests() {

    try {

        const response =
            await fetch(
                `${API_BASE}/leave-requests/pending/manager/${MANAGER_ID}`
            );

        if (!response.ok) {

            const errorMessage =
                await response.text();

            throw new Error(
                errorMessage
            );
        }

        const requests =
            await response.json();

        managerPendingCount.textContent =
            requests.length;

        renderManagerRequests(
            requests
        );

    } catch (error) {

        console.error(error);

        managerPendingCount.textContent =
            "0";

        managerRequestsTableBody.innerHTML = `
            <tr>
                <td colspan="7">
                    ${error.message || "Nu s-au putut încărca cererile."}
                </td>
            </tr>
        `;
    }
}


/* =========================================================
   RENDER REQUESTS
   ========================================================= */

function renderManagerRequests(
    requests
) {

    if (requests.length === 0) {

        managerRequestsTableBody.innerHTML = `
            <tr>
                <td colspan="7">
                    Nu există cereri în așteptare pentru departamentul tău.
                </td>
            </tr>
        `;

        return;
    }

    managerRequestsTableBody.innerHTML =
        "";

    requests.forEach(request => {

        const employee =
            employeesCache.find(
                e =>
                    e.emplId ===
                    request.emplId
            );

        const leaveType =
            leaveTypesCache.find(
                type =>
                    type.leaveTypeId ===
                    request.leaveTypeId
            );

        const employeeName =
            employee
                ? employee.name
                : `Angajat #${request.emplId}`;

        const leaveTypeName =
            leaveType
                ? leaveType.name
                : `Tip #${request.leaveTypeId}`;

        const row =
            document.createElement(
                "tr"
            );

        row.innerHTML = `

            <td>
                ${request.leaveRequestId}
            </td>

            <td>
                ${employeeName}
            </td>

            <td>
                ${leaveTypeName}
            </td>

            <td>
                ${request.startDate}
                -
                ${request.endDate}
            </td>

            <td>
                ${request.workingDays}
            </td>

            <td>

                <span
                    class="status status-pending">

                    ${request.status}

                </span>

            </td>

            <td class="manager-actions">

                <button
                    class="approve-button"
                    onclick="approveRequest(${request.leaveRequestId})">

                    Aprobă

                </button>

                <button
                    class="reject-button"
                    onclick="rejectRequest(${request.leaveRequestId})">

                    Respinge

                </button>

            </td>
        `;

        managerRequestsTableBody
            .appendChild(
                row
            );
    });
}


/* =========================================================
   APPROVE REQUEST
   ========================================================= */

async function approveRequest(
    leaveRequestId
) {

    const confirmed =
        confirm(
            `Sigur vrei să aprobi cererea #${leaveRequestId}?`
        );

    if (!confirmed) {
        return;
    }

    try {

        const response =
            await fetch(
                `${API_BASE}/leave-requests/${leaveRequestId}/approve?managerId=${MANAGER_ID}`,
                {
                    method: "PUT"
                }
            );

        if (!response.ok) {

            const errorMessage =
                await response.text();

            throw new Error(
                errorMessage
            );
        }

        alert(
            "Cererea a fost aprobată."
        );

        await loadPendingRequests();

    } catch (error) {

        alert(error.message);

        console.error(error);
    }
}


/* =========================================================
   REJECT REQUEST
   ========================================================= */

async function rejectRequest(
    leaveRequestId
) {

    const confirmed =
        confirm(
            `Sigur vrei să respingi cererea #${leaveRequestId}?`
        );

    if (!confirmed) {
        return;
    }

    try {

        const response =
            await fetch(
                `${API_BASE}/leave-requests/${leaveRequestId}/reject?managerId=${MANAGER_ID}`,
                {
                    method: "PUT"
                }
            );

        if (!response.ok) {

            const errorMessage =
                await response.text();

            throw new Error(
                errorMessage
            );
        }

        alert(
            "Cererea a fost respinsă."
        );

        await loadPendingRequests();

    } catch (error) {

        alert(error.message);

        console.error(error);
    }
}


/* =========================================================
   LOGOUT
   ========================================================= */

logoutButton.addEventListener(
    "click",
    () => {

        sessionStorage.removeItem(
            "currentUser"
        );

        window.location.href =
            "login.html";
    }
);


/* =========================================================
   INITIALIZE
   ========================================================= */

async function initializeManagerPage() {

    managerName.textContent =
        currentUser.name;

    await loadManager();

    await loadLeaveTypes();

    await loadPendingRequests();
}


initializeManagerPage();