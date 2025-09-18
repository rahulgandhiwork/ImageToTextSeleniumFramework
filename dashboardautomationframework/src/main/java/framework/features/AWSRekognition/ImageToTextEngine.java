package framework.features.AWSRekognition;


import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.rekognition.AmazonRekognition;
import com.amazonaws.services.rekognition.AmazonRekognitionClientBuilder;
import com.amazonaws.services.rekognition.model.DetectTextRequest;
import com.amazonaws.services.rekognition.model.DetectTextResult;
import com.amazonaws.services.rekognition.model.Image;
import com.amazonaws.services.rekognition.model.TextDetection;
import com.aventstack.extentreports.ExtentTest;
import framework.utility.common.Assertion;
import framework.utility.common.jsonUtils;
import framework.utility.logs.LogFile;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;


public class ImageToTextEngine {
    // Detects text in the specified remote image on Google Cloud Storage.

    private static ExtentTest pNode;

    public static ImageToTextEngine init(ExtentTest t1) throws Exception {
        pNode = t1;
        return new ImageToTextEngine();
    }

    public static String awsRekognitionText(String croppedImagePath) throws IOException {
        StringBuilder imgText = new StringBuilder();
        ByteBuffer imageBytes;
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(Paths.get(croppedImagePath));
            imageBytes = ByteBuffer.wrap(bytes);

            BasicAWSCredentials awsCredentials = new BasicAWSCredentials(jsonUtils.aws_access_key_id, jsonUtils.aws_secret_access_key);
            AmazonRekognition rekognitionClient = AmazonRekognitionClientBuilder.standard()
                    .withCredentials(new AWSStaticCredentialsProvider(awsCredentials))
                    .withRegion(jsonUtils.region_name).build();

            DetectTextRequest request = new DetectTextRequest()
                    .withImage(new Image()
                            .withBytes(imageBytes));


            DetectTextResult result = rekognitionClient.detectText(request);
            List<TextDetection> textDetections = result.getTextDetections();

            LogFile.writeLogFile("Extracting Text from :  " + croppedImagePath);
            boolean bFound = false;
            for (TextDetection text : textDetections) {
                if (text.getType().equalsIgnoreCase("WORD")) {
                    imgText.append("|").append(text.getDetectedText());
                    bFound = true;
                }
                LogFile.writeLogFile("Confidence: " + text.getConfidence().toString());
            }
            if (!bFound) {
                imgText.append("No Text found in cropped image");
                LogFile.writeLogFile(imgText.toString());
                pNode.info("No Text found in cropped image");
            }

        } catch (Exception e) {
            pNode.fail(e.getMessage());
            Assertion.raiseExceptionAndContinue(e, pNode);
        }
        return imgText.substring(1);
    }
}