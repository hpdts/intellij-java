package com.study.hpdts;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * Hello world!
 *
 */
class Meal{
    int id;
    int user_id;
    int age;
    double user_weight;
    String name;
    double price;
    int weight;
    int calories;
    double fat;
    double carbs;
    double protein;
    String time_consumed;
    String date_consumed;
    String type;
    boolean favorite;
    String procedence;
}
public class App 
{
    public static void main( String[] args ) throws IOException {
        //System.out.println( "Hello World!" );
        String url_string = "https://git.toptal.com/screeners/calories-json/-/raw/main/calories.json";
        URL url = new URL(url_string);
        HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));
        StringBuilder allLines = new StringBuilder();
        String output = "";
        while((output = bufferedReader.readLine()) != null){
            allLines.append(output);
        }
        System.out.println(allLines);

        JSONArray jsonArray = new JSONArray(allLines.toString());
        //DO A FOR
        System.out.println(jsonArray);
        //JSONObject jsonObject = new JSONObject();
        //JSONObject do = new JSONObject();
    }
}
