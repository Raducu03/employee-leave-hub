const API_BASE =
    "http://localhost:8080/employee-leave-hub/api";


/* =========================================================
   AUTENTIFICARE
   ========================================================= */

const currentUserData =
    sessionStorage.getItem("currentUser");

if (!currentUserData) {
    window.location.href = "login.html";
}

const currentUser =
    JSON.parse(currentUserData);

const CURRENT_EMPLOYEE_ID =
    currentUser.emplId;


/* =========================================================
   ELEMENTE HTML
   ========================================================= */

const employeeName =
    document.getElementById("employeeName");

const headerUserName =
    document.getElementById("headerUserName");

const headerRole =
    document.getElementById("headerRole");

const managerDashboardLink =
    document.getElementById("managerDashboardLink");

const annualLeaveDays =
    document.getElementById("annualLeaveDays");

const availableLeaveDays =
    document.getElementById("availableLeaveDays");

const pendingRequests =
    document.getElementById("pendingRequests");

const requestsTableBody =
    document.getElementById("requestsTableBody");

const newRequestButton =
    document.getElementById("newRequestButton");

const sidebarNewRequestButton =
    document.getElementById("sidebarNewRequestButton");

const myRequestsButton =
    document.getElementById("myRequestsButton");

const dashboardButton =
    document.getElementById("dashboardButton");

const cancelFormButton =
    document.getElementById("cancelFormButton");

const requestFormSection =
    document.getElementById("requestFormSection");

const requestsSection =
    document.getElementById("requestsSection");

const leaveRequestForm =
    document.getElementById("leaveRequestForm");

const leaveTypeSelect =
    document.getElementById("leaveType");

const startDateInput =
    document.getElementById("startDate");

const endDateInput =
    document.getElementById("endDate");

const formMessage =
    document.getElementById("formMessage");

const logoutButton =
    document.getElementById("logoutButton");


// Istoric
const historySection =
    document.getElementById("historySection");

const historyTitle =
    document.getElementById("historyTitle");

const historyTableBody =
    document.getElementById("historyTableBody");

const closeHistoryButton =
    document.getElementById("closeHistoryButton");


// Attachment
const attachmentGroup =
    document.getElementById("attachmentGroup");

const attachmentFileInput =
    document.getElementById("attachmentFile");


/* =========================================================
   CACHE
   ========================================================= */

let employeesCache = [];
let leaveTypesCache = [];


/* =========================================================
   MESAJE FORMULAR
   ========================================================= */

function clearFormMessage() {
    formMessage.textContent = "";
}


/* =========================================================
   ROL
   ========================================================= */

headerUserName.textContent =
    currentUser.name;

headerRole.textContent =
    currentUser.role;


if (currentUser.role === "DEPT_RESP") {

    managerDashboardLink.classList.remove(
        "hidden"
    );

} else {

    managerDashboardLink.classList.add(
        "hidden"
    );
}


/* =========================================================
   ÎNCĂRCARE ANGAJAT
   ========================================================= */

async function loadEmployee() {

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

        const employee =
            employeesCache.find(
                e =>
                    e.emplId ===
                    CURRENT_EMPLOYEE_ID
            );

        if (!employee) {

            throw new Error(
                "Angajatul nu a fost găsit."
            );
        }

        employeeName.textContent =
            employee.name;

        headerUserName.textContent =
            employee.name;

        annualLeaveDays.textContent =
            employee.annualLeaveDays;

        availableLeaveDays.textContent =
            employee.availableLeaveDays;

    } catch (error) {

        console.error(error);
    }
}


/* =========================================================
   TIPURI CONCEDIU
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


        leaveTypeSelect.innerHTML = `
            <option value="">
                Selectează tipul
            </option>
        `;


        leaveTypesCache.forEach(type => {

            const option =
                document.createElement(
                    "option"
                );

            option.value =
                type.leaveTypeId;

            option.textContent =
                `${type.name} (${type.code})`;

            leaveTypeSelect.appendChild(
                option
            );
        });

    } catch (error) {

        console.error(error);
    }
}


/* =========================================================
   AFIȘARE / ASCUNDERE ATTACHMENT
   ========================================================= */

leaveTypeSelect.addEventListener(
    "change",
    () => {

        clearFormMessage();

        const selectedLeaveTypeId =
            Number(
                leaveTypeSelect.value
            );

        const selectedLeaveType =
            leaveTypesCache.find(
                type =>
                    type.leaveTypeId ===
                    selectedLeaveTypeId
            );


        if (
            selectedLeaveType &&
            selectedLeaveType.requiresAttachment === true
        ) {

            attachmentGroup.classList.remove(
                "hidden"
            );

            attachmentFileInput.required =
                true;

        } else {

            attachmentGroup.classList.add(
                "hidden"
            );

            attachmentFileInput.required =
                false;

            attachmentFileInput.value =
                "";
        }
    }
);


/* =========================================================
   CURĂȚARE MESAJ LA MODIFICAREA FORMULARULUI
   ========================================================= */

startDateInput.addEventListener(
    "input",
    clearFormMessage
);

endDateInput.addEventListener(
    "input",
    clearFormMessage
);

attachmentFileInput.addEventListener(
    "change",
    clearFormMessage
);


/* =========================================================
   CERERI ANGAJAT
   ========================================================= */

async function loadRequests() {

    try {

        const response =
            await fetch(
                `${API_BASE}/leave-requests/employee/${CURRENT_EMPLOYEE_ID}`
            );

        if (!response.ok) {

            throw new Error(
                "Nu s-au putut încărca cererile."
            );
        }

        const requests =
            await response.json();

        renderRequests(
            requests
        );


        const pendingCount =
            requests.filter(
                request =>
                    request.status ===
                    "PENDING"
            ).length;


        pendingRequests.textContent =
            pendingCount;

    } catch (error) {

        console.error(error);

        requestsTableBody.innerHTML = `
            <tr>
                <td colspan="7">
                    Nu s-au putut încărca cererile.
                </td>
            </tr>
        `;
    }
}


/* =========================================================
   AFIȘARE CERERI
   ========================================================= */

function renderRequests(
    requests
) {

    if (requests.length === 0) {

        requestsTableBody.innerHTML = `
            <tr>
                <td colspan="7">
                    Nu există cereri de concediu.
                </td>
            </tr>
        `;

        return;
    }


    requestsTableBody.innerHTML =
        "";


    requests.forEach(request => {

        const row =
            document.createElement(
                "tr"
            );


        let actions = "-";


        if (
            request.status === "PENDING"
            ||
            request.status === "APPROVED"
        ) {

            actions = `
                <button
                    class="cancel-request-button"
                    onclick="cancelRequest(${request.leaveRequestId})">

                    Anulează

                </button>
            `;
        }


        row.innerHTML = `

            <td>
                ${request.leaveRequestId}
            </td>

            <td>
                ${getLeaveTypeLabel(
                    request.leaveTypeId
                )}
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
                    class="status ${getStatusClass(
                        request.status
                    )}">

                    ${request.status}

                </span>

            </td>

            <td>
                ${actions}
            </td>

            <td>

                <button
                    class="history-button"
                    onclick="showHistory(${request.leaveRequestId})">

                    Vezi istoric

                </button>

            </td>
        `;


        requestsTableBody.appendChild(
            row
        );
    });
}


/* =========================================================
   ISTORIC CERERE
   ========================================================= */

async function showHistory(
    leaveRequestId
) {

    historySection.classList.remove(
        "hidden"
    );


    historyTitle.textContent =
        `Istoric cerere #${leaveRequestId}`;


    historyTableBody.innerHTML = `
        <tr>
            <td colspan="5">
                Se încarcă istoricul...
            </td>
        </tr>
    `;


    historySection.scrollIntoView({
        behavior: "smooth"
    });


    try {

        const response =
            await fetch(
                `${API_BASE}/leave-workflows/request/${leaveRequestId}`
            );


        if (!response.ok) {

            const message =
                await response.text();

            throw new Error(
                message ||
                "Nu s-a putut încărca istoricul."
            );
        }


        const history =
            await response.json();


        renderHistory(
            history
        );

    } catch (error) {

        console.error(error);

        historyTableBody.innerHTML = `
            <tr>
                <td colspan="5">
                    ${error.message}
                </td>
            </tr>
        `;
    }
}


/* =========================================================
   AFIȘARE ISTORIC
   ========================================================= */

function renderHistory(
    history
) {

    if (history.length === 0) {

        historyTableBody.innerHTML = `
            <tr>
                <td colspan="5">
                    Nu există modificări înregistrate pentru această cerere.
                </td>
            </tr>
        `;

        return;
    }


    historyTableBody.innerHTML =
        "";


    history.forEach(item => {

        const row =
            document.createElement(
                "tr"
            );


        const changedBy =
            getEmployeeName(
                item.emplId
            );


        const formattedDate =
            formatDateTime(
                item.changedAt
            );


        row.innerHTML = `

            <td>
                ${item.oldStatus || "-"}
            </td>

            <td>

                <span
                    class="status ${getStatusClass(
                        item.currentStatus
                    )}">

                    ${item.currentStatus || "-"}

                </span>

            </td>

            <td>
                ${changedBy}
            </td>

            <td>
                ${formattedDate}
            </td>

            <td>
                ${item.comment || "-"}
            </td>
        `;


        historyTableBody.appendChild(
            row
        );
    });
}


/* =========================================================
   NUME ANGAJAT DIN ID
   ========================================================= */

function getEmployeeName(
    emplId
) {

    const employee =
        employeesCache.find(
            employee =>
                employee.emplId ===
                emplId
        );


    if (employee) {

        return employee.name;
    }


    return `Angajat #${emplId}`;
}


/* =========================================================
   FORMAT DATĂ
   ========================================================= */

function formatDateTime(
    value
) {

    if (!value) {
        return "-";
    }


    const date =
        new Date(value);


    if (
        Number.isNaN(
            date.getTime()
        )
    ) {

        return value;
    }


    return date.toLocaleString(
        "ro-RO"
    );
}


/* =========================================================
   ÎNCHIDERE ISTORIC
   ========================================================= */

closeHistoryButton.addEventListener(
    "click",
    () => {

        historySection.classList.add(
            "hidden"
        );
    }
);


/* =========================================================
   ANULARE CERERE
   ========================================================= */

async function cancelRequest(
    leaveRequestId
) {

    const confirmed =
        confirm(
            `Sigur vrei să anulezi cererea #${leaveRequestId}?`
        );


    if (!confirmed) {
        return;
    }


    try {

        const response =
            await fetch(
                `${API_BASE}/leave-requests/${leaveRequestId}/cancel`,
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
            "Cererea a fost anulată cu succes."
        );


        historySection.classList.add(
            "hidden"
        );


        await loadRequests();
        await loadEmployee();

    } catch (error) {

        alert(
            error.message
        );

        console.error(
            error
        );
    }
}


/* =========================================================
   NUME TIP CONCEDIU
   ========================================================= */

function getLeaveTypeLabel(
    leaveTypeId
) {

    const leaveType =
        leaveTypesCache.find(
            type =>
                type.leaveTypeId ===
                leaveTypeId
        );


    if (leaveType) {

        return leaveType.name;
    }


    switch (leaveTypeId) {

        case 1:
            return "Concediu de odihnă";

        case 2:
            return "Concediu medical";

        case 3:
            return "Concediu fără plată";
                    case 4:
            return "Evenimente speciale";

        default:
            return "Necunoscut";
    }
}


/* =========================================================
   CLASĂ STATUS
   ========================================================= */

function getStatusClass(
    status
) {

    switch (status) {

        case "PENDING":
            return "status-pending";

        case "APPROVED":
            return "status-approved";

        case "REJECTED":
            return "status-rejected";

        case "CANCELLED":
            return "status-cancelled";

        default:
            return "";
    }
}


/* =========================================================
   FORMULAR CERERE NOUĂ
   ========================================================= */

function showNewRequestForm() {

    clearFormMessage();

    requestFormSection
        .classList
        .remove(
            "hidden"
        );


    requestFormSection
        .scrollIntoView({
            behavior: "smooth"
        });
}


newRequestButton.addEventListener(
    "click",
    showNewRequestForm
);


sidebarNewRequestButton.addEventListener(
    "click",
    showNewRequestForm
);


/* =========================================================
   CERERILE MELE
   ========================================================= */

myRequestsButton.addEventListener(
    "click",
    () => {

        requestsSection.scrollIntoView({
            behavior: "smooth"
        });
    }
);


/* =========================================================
   DASHBOARD
   ========================================================= */

dashboardButton.addEventListener(
    "click",
    () => {

        window.scrollTo({
            top: 0,
            behavior: "smooth"
        });
    }
);


/* =========================================================
   RENUNȚARE FORMULAR
   ========================================================= */

cancelFormButton.addEventListener(
    "click",
    () => {

        requestFormSection
            .classList
            .add(
                "hidden"
            );


        leaveRequestForm.reset();

        attachmentGroup.classList.add(
            "hidden"
        );

        attachmentFileInput.required =
            false;

        clearFormMessage();
    }
);


/* =========================================================
   SALVARE ATTACHMENT
   ========================================================= */

async function createAttachmentForRequest(
    leaveRequestId,
    file
) {

    const attachmentBody = {

        leaveRequestId:
            leaveRequestId,

        fileName:
            file.name,

        filePath:
            `uploads/${file.name}`
    };


    const response =
        await fetch(
            `${API_BASE}/attachments`,
            {
                method: "POST",

                headers: {
                    "Content-Type":
                        "application/json"
                },

                body:
                    JSON.stringify(
                        attachmentBody
                    )
            }
        );


    if (!response.ok) {

        const errorMessage =
            await response.text();

        throw new Error(
            errorMessage ||
            "Nu s-a putut salva atașamentul."
        );
    }


    return await response.json();
}


/* =========================================================
   CREARE CERERE
   ========================================================= */

leaveRequestForm.addEventListener(
    "submit",
    async event => {

        event.preventDefault();

        clearFormMessage();


        const leaveTypeId =
            Number(
                leaveTypeSelect.value
            );


        const startDate =
            startDateInput.value;


        const endDate =
            endDateInput.value;


        if (
            !leaveTypeId
            ||
            !startDate
            ||
            !endDate
        ) {

            formMessage.textContent =
                "Completează toate câmpurile.";

            return;
        }


        const selectedLeaveType =
            leaveTypesCache.find(
                type =>
                    type.leaveTypeId ===
                    leaveTypeId
            );


        const requiresAttachment =
            selectedLeaveType &&
            selectedLeaveType.requiresAttachment === true;


        const selectedFile =
            attachmentFileInput.files.length > 0
                ? attachmentFileInput.files[0]
                : null;


        if (
            requiresAttachment &&
            !selectedFile
        ) {

            formMessage.textContent =
                "Atașamentul este obligatoriu pentru acest tip de concediu.";

            return;
        }


        const requestBody = {

            emplId:
                CURRENT_EMPLOYEE_ID,

            leaveTypeId:
                leaveTypeId,

            startDate:
                startDate,

            endDate:
                endDate
        };


        try {

            /* ---------------------------------------------
               1. Creăm cererea
               --------------------------------------------- */

            const response =
                await fetch(
                    `${API_BASE}/leave-requests`,
                    {
                        method: "POST",

                        headers: {
                            "Content-Type":
                                "application/json"
                        },

                        body:
                            JSON.stringify(
                                requestBody
                            )
                    }
                );


            if (!response.ok) {

                const errorMessage =
                    await response.text();

                throw new Error(
                    errorMessage
                );
            }


            const createdRequest =
                await response.json();


            /* ---------------------------------------------
               2. Dacă necesită attachment,
                  salvăm attachment-ul
               --------------------------------------------- */

            if (
                requiresAttachment &&
                selectedFile
            ) {

                await createAttachmentForRequest(
                    createdRequest.leaveRequestId,
                    selectedFile
                );
            }
                        /* ---------------------------------------------
               3. Mesaj succes
               --------------------------------------------- */

            if (requiresAttachment) {

                formMessage.textContent =
                    `Cererea #${createdRequest.leaveRequestId} și atașamentul au fost salvate cu succes.`;

            } else {

                formMessage.textContent =
                    `Cererea #${createdRequest.leaveRequestId} a fost trimisă cu succes.`;
            }


            /* ---------------------------------------------
               4. Reset formular
               --------------------------------------------- */

            leaveRequestForm.reset();

            attachmentGroup.classList.add(
                "hidden"
            );

            attachmentFileInput.required =
                false;


            /* ---------------------------------------------
               5. Refresh date
               --------------------------------------------- */

            await loadRequests();
            await loadEmployee();

        } catch (error) {

            formMessage.textContent =
                error.message;

            console.error(
                error
            );
        }
    }
);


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
   INITIALIZARE
   ========================================================= */

async function initializeApp() {

    employeeName.textContent =
        currentUser.name;

    headerUserName.textContent =
        currentUser.name;


    await loadEmployee();

    await loadLeaveTypes();

    await loadRequests();
}


initializeApp();