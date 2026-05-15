package com.noir.dialer;

import android.net.Uri;
import android.os.Build;
import android.telecom.Connection;
import android.telecom.ConnectionRequest;
import android.telecom.ConnectionService;
import android.telecom.DisconnectCause;
import android.telecom.PhoneAccountHandle;
import android.telecom.TelecomManager;

/**
 * ConnectionService — this is what makes Android recognize us as a real dialer.
 * Without this, we're just another app with a CALL_PHONE permission.
 */
public class NoirConnectionService extends ConnectionService {

    @Override
    public Connection onCreateOutgoingConnection(
            PhoneAccountHandle connectionManagerPhoneAccount,
            ConnectionRequest request) {

        String number = request.getAddress() != null
                ? request.getAddress().getSchemeSpecificPart()
                : "Unknown";

        NoirConnection connection = new NoirConnection(number);
        connection.setConnectionProperties(Connection.PROPERTY_SELF_MANAGED);
        connection.setAddress(request.getAddress(), TelecomManager.PRESENTATION_ALLOWED);
        connection.setCallerDisplayName(number, TelecomManager.PRESENTATION_ALLOWED);
        connection.setDialing();
        connection.setAudioModeIsVoip(false);

        return connection;
    }

    @Override
    public Connection onCreateOutgoingConnectionFailed(
            PhoneAccountHandle connectionManagerPhoneAccount,
            ConnectionRequest request) {
        return super.onCreateOutgoingConnectionFailed(connectionManagerPhoneAccount, request);
    }

    @Override
    public Connection onCreateIncomingConnection(
            PhoneAccountHandle connectionManagerPhoneAccount,
            ConnectionRequest request) {

        String number = request.getAddress() != null
                ? request.getAddress().getSchemeSpecificPart()
                : "Unknown";

        NoirConnection connection = new NoirConnection(number);
        connection.setConnectionProperties(Connection.PROPERTY_SELF_MANAGED);
        connection.setAddress(request.getAddress(), TelecomManager.PRESENTATION_ALLOWED);
        connection.setCallerDisplayName(number, TelecomManager.PRESENTATION_ALLOWED);
        connection.setRinging();
        connection.setAudioModeIsVoip(false);

        return connection;
    }

    @Override
    public void onCreateIncomingConnectionFailed(
            PhoneAccountHandle connectionManagerPhoneAccount,
            ConnectionRequest request) {
        super.onCreateIncomingConnectionFailed(connectionManagerPhoneAccount, request);
    }

    /**
     * Our custom Connection that handles call state transitions.
     */
    static class NoirConnection extends Connection {

        private final String number;

        NoirConnection(String number) {
            this.number = number;
        }

        @Override
        public void onAnswer() {
            setActive();
        }

        @Override
        public void onDisconnect() {
            setDisconnected(new DisconnectCause(DisconnectCause.LOCAL));
            destroy();
        }

        @Override
        public void onReject() {
            setDisconnected(new DisconnectCause(DisconnectCause.REJECTED));
            destroy();
        }

        @Override
        public void onAbort() {
            setDisconnected(new DisconnectCause(DisconnectCause.ERROR));
            destroy();
        }

        public String getNumber() {
            return number;
        }
    }
}
