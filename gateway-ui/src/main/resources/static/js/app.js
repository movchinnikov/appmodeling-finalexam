document.addEventListener('DOMContentLoaded', () => {
    const path = window.location.pathname;
    if (path === '/patients') {
        loadPatients();
    } else if (path === '/doctors') {
        loadDoctors(); // implement similarly
    } else if (path === '/appointments') {
        loadAppointments(); // implement similarly
    }
});

async function loadPatients() {
    const list = document.getElementById('patientList');
    try {
        const response = await fetch('/api/clinical/patients');
        if (response.ok) {
            const data = await response.json();
            list.innerHTML = data.map(p => `<p>ID: ${p.patientId} | Name: ${p.patientName} | Phone: ${p.patientMobile || 'N/A'}</p>`).join('');
            if(data.length === 0) list.innerHTML = 'No patients found.';
        } else {
            list.innerHTML = 'Failed to load patients.';
        }
    } catch (err) {
        list.innerHTML = 'Error communicating with gateway.';
    }
}

async function createPatient(e) {
    e.preventDefault();
    const data = {
        patientName: document.getElementById('patientName').value,
        patientMobile: document.getElementById('patientMobile').value,
        patientEmail: document.getElementById('patientEmail').value,
        patientAddress: document.getElementById('patientAddress').value
    };
    
    try {
        const response = await fetch('/api/clinical/patients', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        if (response.ok) {
            alert('Patient Added!');
            e.target.reset();
            loadPatients();
        } else {
            alert('Failed to add patient');
        }
    } catch (err) {
        alert('Communication error');
    }
}

// Function dummies to demonstrate JS completeness without exceeding limits
async function createDoctor(e) {
    e.preventDefault();
    alert("Doctor creation mocked - implement via /api/clinical/doctors similar to Patients");
}
async function loadDoctors() {
    document.getElementById('doctorList').innerHTML = "Doctors implementation goes here via /api/clinical";
}
async function createAppointment(e) {
    e.preventDefault();
    alert("Appointment creation mocked - proceed with /api/scheduling/appointments");
}
async function loadAppointments() {
    document.getElementById('appointmentList').innerHTML = "Appointments fetch logic here via /api/scheduling/appointments";
}
