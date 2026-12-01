
document.addEventListener("DOMContentLoaded", function () {

    const addressOptions = document.querySelectorAll(".address-option");

    function updateSelectedAddress() {

        addressOptions.forEach(function (option) {

            const radio = option.querySelector('input[type="radio"]');

            if (radio && radio.checked) {
                option.classList.add("selected");
            } else {
                option.classList.remove("selected");
            }

        });
    }

    addressOptions.forEach(function (option) {

        const radio = option.querySelector('input[type="radio"]');

        if (radio) {
            radio.addEventListener("change", updateSelectedAddress);
        }

    });

    updateSelectedAddress();

});
