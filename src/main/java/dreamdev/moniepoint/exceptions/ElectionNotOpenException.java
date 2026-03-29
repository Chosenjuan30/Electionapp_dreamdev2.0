package dreamdev.moniepoint.exceptions;

import dreamdev.moniepoint.data.models.ElectionStatus;

public class ElectionNotOpenException extends ElectionAppException {
    public ElectionNotOpenException(String title, ElectionStatus status) {
        super("Election '" + title + "' is not open for voting. Current status: " + status + ".");
    }
}
