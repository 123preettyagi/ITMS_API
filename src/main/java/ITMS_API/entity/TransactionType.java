package ITMS_API.entity;

public enum TransactionType {
    BOOKING_SERVICE("Booking Services"),
    GENERAL_DONATION("General Donation"),
    ANNADHANAM_DONATION("Annadhanam Donation"),
    THIRUPPANI_DONATION("Thiruppani Donation"),
    DCB_AUCTION("DCB / Auction Collection");

    private final String label;

    TransactionType(String label) { this.label = label; }

    public String getLabel() { return label; }
}