document.addEventListener('DOMContentLoaded', function () {
    const seats = document.querySelectorAll('.seat:not(.occupied)');
    const selectedSeatsEl = document.getElementById('selectedSeats');
    const totalPriceEl = document.getElementById('totalPrice');
    const seatsInput = document.getElementById('seatsInput');
    const submitBtn = document.getElementById('submitBtn');
    const selected = new Map();

    function updateSummary() {
        if (selected.size === 0) {
            selectedSeatsEl.textContent = 'Chưa chọn'; totalPriceEl.textContent = '0đ';
            submitBtn.disabled = true; seatsInput.value = ''; return;
        }
        let total = 0; const arr = [];
        selected.forEach((price, code) => { arr.push(code); total += price; });
        selectedSeatsEl.textContent = arr.sort().join(', ');
        totalPriceEl.textContent = total.toLocaleString('vi-VN') + 'đ';
        seatsInput.value = arr.join(','); submitBtn.disabled = false;
    }

    seats.forEach(seat => {
        seat.addEventListener('click', function () {
            const seatCode = this.dataset.seat;
            const price = parseFloat(this.dataset.price) || 0;
            if (selected.has(seatCode)) { selected.delete(seatCode); this.classList.remove('selected'); }
            else { selected.set(seatCode, price); this.classList.add('selected'); }
            updateSummary();
        });
    });
});