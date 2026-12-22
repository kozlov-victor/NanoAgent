
package com.agent.nano.http;

import javax.microedition.io.Connector;
import javax.microedition.io.HttpConnection;
import java.io.IOException;
import java.io.InputStream;

public final class HttpTest {

    private static final String URL =
        "http://vakozlov.alwaysdata.net/index.html";

    private HttpTest() {

    }


    public static void start() {
        Thread thread = new Thread(new Runnable() {
            public void run() {
                execute();
            }
        });
        thread.start();
    }

    private static void execute() {
        HttpConnection connection = null;
        InputStream input = null;

        try {
            System.out.println("HTTP: connecting to " + URL);

            connection = (HttpConnection)
                    Connector.open(URL);

            if (connection == null) {
                System.out.println("Connector.open returned NULL!");
                return;
            }

            connection.setRequestMethod(
                HttpConnection.GET
            );

            int status = connection.getResponseCode();

            System.out.println("HTTP status: " + status);

            if (status == HttpConnection.HTTP_OK) {
                input = connection.openInputStream();

                int ch;
                int count = 0;

                while ((ch = input.read()) != -1
                        && count < 512) {
                    //(String.valueOf((char)ch));
                    count++;
                }
                System.out.println("HTTP response:");
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("HTTP error: " + e.toString());

        } finally {
            try {
                if (input != null) {
                    input.close();
                }
            } catch (IOException e) {
            }

            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (IOException e) {
            }
        }

        System.out.println("HTTP: finished");
    }
}
