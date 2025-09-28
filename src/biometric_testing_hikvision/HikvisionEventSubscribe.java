/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package biometric_testing_hikvision;

/**
 *
 * @author dilip
 */
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.client.methods.CloseableHttpResponse;

public class HikvisionEventSubscribe {
    public static void main(String[] args) {
        String ip = "172.20.10.4";   // device IP
        String username = "admin";
        String password = "FV7721479";

        try {
            CredentialsProvider credsProvider = new BasicCredentialsProvider();
            credsProvider.setCredentials(
                    new AuthScope(ip, 80),
                    new UsernamePasswordCredentials(username, password)
            );

            try (CloseableHttpClient client = HttpClients.custom()
                    .setDefaultCredentialsProvider(credsProvider)
                    .build()) {

                HttpPost post = new HttpPost("http://" + ip + "/ISAPI/Event/notification/subscribe");

                String body =
                        "<SubscribeEvent xmlns=\"http://www.isapi.org/ver20/XMLSchema\">" +
                        "<eventMode>all</eventMode>" +
                        "<addressingFormatType>ipaddress</addressingFormatType>" +
                        "<ipAddress>172.20.10.3</ipAddress>" + // <-- your Java server
                        "<portNo>8080</portNo>" +
                        "<protocolType>HTTP</protocolType>" +
                        "</SubscribeEvent>";

                post.setEntity(new StringEntity(body));
                post.setHeader("Content-Type", "application/xml");

                try (CloseableHttpResponse response = client.execute(post)) {
                    System.out.println("Status: " + response.getStatusLine());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

