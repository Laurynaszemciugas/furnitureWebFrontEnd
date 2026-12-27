package com.example.demo.Common;

import com.example.demo.Common.DTOS.PlacesToBreak;
import com.example.demo.Common.Logic.ErrorDisplay;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.Entity.MaterialImageData;
import com.example.demo.Entity.ProductImageData;
import com.example.demo.Entity.UserSettings;
import com.example.demo.Enums.ImageLogic;
import com.example.demo.Enums.Warnings;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import lombok.Setter;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Service
@Setter
public class Common {

    CommonComponents commonComponents;
    ErrorDisplay errorDisplay;
    SessionCrafter sessionCrafter;

    Consumer<Boolean> booleanConsumer;



    public Common(CommonComponents commonComponents) {
        this.commonComponents = commonComponents;
        this.errorDisplay = new ErrorDisplay(commonComponents);
        this.sessionCrafter = new SessionCrafter();

    }





    public String extractMainImage(List<ProductImageData> productImage, List<MaterialImageData> materialImage){

        String mainImage = "No_picture.png";

        if(productImage == null){
            for(var s : materialImage){
                if(s.getImageLogic().equals(ImageLogic.Main)){
                    if(s.getImageData() == null) {
                        mainImage = s.getImageUrl();
                    }
                    else{
                        mainImage = imageMaker(s.getImageData(),s.getImageType());
                    }
                }
            }
        }
        else{

            for(var s : productImage){
                if(s.getImageLogic().equals(ImageLogic.Main)){
                    mainImage = s.getImageUrl();
                }
            }

        }

        return mainImage;

    }



    public String dateFormatter(LocalDate date, String yyyymmdd) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(yyyymmdd);
        String formattedDate = date.format(formatter);

        return formattedDate;
    }

    public String dateFormatterLocalDateTime(LocalDateTime date, String yyyymmdd) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(yyyymmdd);
        String formattedDate = date.format(formatter);

        return formattedDate;
    }

    public LocalDate currentMonthStart(){
        return dateCrafter(0,0,0,0,true);
    }

    public LocalDate nextMonthDate(){
        return dateCrafter(0,1,1,0,true);
    }



    public LocalDate dateCrafter(int minusMonth, int plusMonth, int minusDays, int plusDays, boolean startOfMonth) {

        LocalDate date = LocalDate.now();

        // start with this because this makes the date always to be 01 day
        if (startOfMonth) {
            date = date.withDayOfMonth(1);
        }

        if (plusDays > 0) {
            date = date.plusDays(plusDays);
        }

        if (minusDays > 0) {
            date = date.minusDays(minusDays);
        }

        if (minusMonth > 0) {
            date = date.minusMonths(minusMonth);
        }

        if (plusMonth > 0) {
            date = date.plusMonths(plusMonth);
        }


        return date;

    }


    public boolean checkIfUserConnected() {
        boolean loggedIn = false; // replace with real auth check

        return loggedIn;
    }


    public double diffrenceCalculator(double currentValue, double oldValue) {


        double value = 0;

        if (oldValue == 0) {
            value = 0.0;
        } else {
            value = ((currentValue - oldValue) / oldValue) * 100;
        }

        if (currentValue == 0.0 && oldValue == 0.0) {
            value = 0.0;
        }


        return value;
    }

    public VerticalLayout lastMonthTrend(
            Object now,
            Object was,
            LocalDate chosenDate,
            boolean useValueComparison
    ){

        VerticalLayout h = new VerticalLayout();
        h.setPadding(false);
        h.setSpacing(false);

        if(useValueComparison) {

            String moreThanZeroColor = "Green";
            String lessThanZeroColor = "Red";

            Span span = commonComponents.spanCrafter("","stat-description");
            Span comparedSpan = commonComponents.spanCrafter("","stat-description");

            double nowValue = toDouble(now);
            double wasValue = toDouble(was);


            LocalDate preFrom = chosenDate.withDayOfMonth(1).minusMonths(1);

            LocalDate preTo = preFrom.plusMonths(1).minusDays(1);


            double changePercent = diffrenceCalculator(nowValue, wasValue);

            String moreLess = "";

            if (changePercent > 0 && nowValue > wasValue) {
                span.getStyle().set("color", moreThanZeroColor);
                moreLess = "▲";
            } else if (changePercent < 0 && nowValue < wasValue) {
                span.getStyle().set("color", lessThanZeroColor);
                moreLess = "▼";
            } else {
                span.getStyle().set("color", "gray");
                moreLess = "▼";
            }
            String formatedText = String.format("%s %.2f%s ", moreLess, changePercent, "%");
            String formatedVs = String.format("vs %s - %s", dateFormatter(preFrom, "MMMM d"), dateFormatter(preTo, "MMMM d, yyyy"));

            span.setText(formatedText);
            comparedSpan.setText(formatedVs);
            comparedSpan.addClassName("stat-description");


            h.add(
                    span,
                    comparedSpan
            );




        }
        else{
            Span span = new Span();
            span.addClassName("stat-description");
            span.setText(was + " Units");
            h.add(span);
        }



        return h;
    }


    public void trendColoring(
            String moreThanZeroColor,
            String lessThanZeroColor,
            Object now,
            Object was,
            double changePercent,
            Span trend
    ) {

        double nowValue = toDouble(now);
        double wasValue = toDouble(was);





        if (changePercent > 0 && nowValue > wasValue) {
            trend.getStyle().set("color", moreThanZeroColor);
        } else if (changePercent < 0 && nowValue < wasValue) {
            trend.getStyle().set("color", lessThanZeroColor);
        } else {
            trend.getStyle().set("color", "gray");
        }
    }


    private double toDouble(Object value) {
        if (value == null) return 0.0;

        if (value instanceof Number number) {
            return number.doubleValue();
        }

        return 0.0;
    }

    public String imageMaker(byte[] data, String mimeType) {

        System.out.println("balright");

        String base64 = java.util.Base64.getEncoder().encodeToString(data);
        String source = "data:" + mimeType + ";base64," + base64;

        return source;
    }

    public String dateFormatter(LocalDateTime localDateTime) {

        UserSettings userSettings = sessionCrafter.extractSession("settings", UserSettings.class);

        String format = "";

        if (userSettings == null) {

            format = "yyyy";

        } else {


         userSettings.getDateFormat().getPattern();
    }

        System.out.println("format");
        System.out.println(format);

        DateTimeFormatter dateTimeFormatter;
        if (localDateTime != null) {
            dateTimeFormatter = DateTimeFormatter.ofPattern(userSettings.getDateFormat().getPattern());
        } else {
            return "null";
        }
        return localDateTime.format(dateTimeFormatter);
    }

    public String dateFormatterWithFormat(LocalDateTime localDateTime, String format) {


        DateTimeFormatter dateTimeFormatter;
        if (localDateTime != null) {
            dateTimeFormatter = DateTimeFormatter.ofPattern(format);
        } else {
            return "null";
        }
        return localDateTime.format(dateTimeFormatter);
    }

    public void customNavigate(String navigateTo) {
        // if null user is not navigated to nowhere

        if(navigateTo != null) {
            sessionCrafter.createSession("lastSeen",navigateTo);
            UI.getCurrent().navigate(navigateTo);
        }
    }

    public boolean isUserLoggedIn(){

        String JWT = sessionCrafter.extractSession("JWT",String.class);

        if(JWT == null || JWT.isEmpty()){
            return false;
        }

        return true;
    }

    public void reNavigateUsingSession(){
        UI.getCurrent().navigate(sessionCrafter.extractSession("lastSeen",String.class));
    }

    public Double calculatePrice(Double price, double discount) {
        return Math.round((price - (price * (discount / 100))) * 100.0) / 100.0;
    }

    public void customActionsForNotification(String message, Warnings warning, String navigateInCaseOfSuccess, boolean showCorrectAnswer) {
        boolean canNavigate = errorDisplay.customActionsForNotification(message, warning, showCorrectAnswer);

        if (canNavigate) {
            customNavigate(navigateInCaseOfSuccess);
        }


    }


    public void deleteConfirmation(String productName) {
        ConfirmDialog dialog = new ConfirmDialog();

        dialog.setHeader("Warning (DELETE ACTION)");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(false);
        content.setPadding(false);

        Span line = new Span(String.format("%s '%s' %s", "Please enter ", productName.toUpperCase(), "to remove a selected item"));
        line.getStyle().set("color", "red");

        Span lilWarning = commonComponents.spanCrafterWordNoHide("Deleting not always delete an item if it's been used, the item will be set to 'DISABLED' 'INACTIVE' depending on item","stat-title");

        TextField confirmName = new TextField("Enter product name");
        confirmName.setWidthFull();



        content.add(line,
                confirmName,
                lilWarning
        );


        dialog.setCancelable(true);
        dialog.setConfirmText("Remove");
        dialog.setCancelText("Go back");


        dialog.addConfirmListener(event -> {
            if (confirmName.getValue().equals(productName.toUpperCase())) {
                booleanConsumer.accept(true);

            } else {
                commonComponents.showNotification("Selected item was not removed verification failed ", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.ERROR);
                booleanConsumer.accept(false);
            }
        });

        dialog.addCancelListener(event -> {
        });

        dialog.add(content);

        dialog.open();

    }

    public void warningConfirmation(String actionName) {
        ConfirmDialog dialog = new ConfirmDialog();

        dialog.setHeader("Warning (Action that might effect your status)");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(false);
        content.setPadding(false);

        Span line = new Span(String.format("%s '%s' %s", "Please enter ", "CONFIRM", "to confirm an action"));
        line.getStyle().set("color", "red");

        Span lilWarning = commonComponents.spanCrafterWordNoHide("Action that you are trying to make [" + actionName + "]" + " this cannot be reverted" ,"stat-title");

        TextField confirmName = new TextField("Enter Confirmation");
        confirmName.setWidthFull();



        content.add(line,
                confirmName,
                lilWarning
        );


        dialog.setCancelable(true);
        dialog.setConfirmText("Remove");
        dialog.setCancelText("Go back");


        dialog.addConfirmListener(event -> {
            if (confirmName.getValue().equals("CONFIRM")) {
                booleanConsumer.accept(true);

            } else {
                commonComponents.showNotification("Verification failed ", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.ERROR);
                booleanConsumer.accept(false);
            }
        });

        dialog.addCancelListener(event -> {
        });

        dialog.add(content);

        dialog.open();

    }

    public void actualDeleteConfirmation(String productName) {
        ConfirmDialog dialog = new ConfirmDialog();

        dialog.setHeader("Warning (DELETE ACTION)");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(false);
        content.setPadding(false);

        Span line = new Span(String.format("%s '%s' %s", "Please enter ", productName.toUpperCase(), "to remove a selected item"));
        line.getStyle().set("color", "red");

        Span lilWarning = commonComponents.spanCrafterWordNoHide("Deleting selected item this action cannot be reversed","stat-title");

        TextField confirmName = new TextField("Enter product name");
        confirmName.setWidthFull();



        content.add(line,
                confirmName,
                lilWarning
        );


        dialog.setCancelable(true);
        dialog.setConfirmText("Remove");
        dialog.setCancelText("Go back");


        dialog.addConfirmListener(event -> {
            if (confirmName.getValue().equals(productName.toUpperCase())) {
                booleanConsumer.accept(true);

            } else {
                commonComponents.showNotification("Selected item was not removed verification failed ", 3000, Notification.Position.BOTTOM_CENTER, NotificationVariant.ERROR);
                booleanConsumer.accept(false);
            }
        });

        dialog.addCancelListener(event -> {
        });

        dialog.add(content);

        dialog.open();

    }



    public void timer(int time){
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    public String hexToRgba(String hex, double opacity) {
        hex = hex.replace("#", "");

        int red = Integer.parseInt(hex.substring(0, 2), 16);
        int green = Integer.parseInt(hex.substring(2, 4), 16);
        int blue = Integer.parseInt(hex.substring(4, 6), 16);

        return "rgba(" + red + ", " + green + ", " + blue + ", " + opacity + ")";
    }



    public void reloadPage(){
        UI.getCurrent().getPage().reload();
    }


    public String textConverter(String text){


        List<PlacesToBreak> placesOfTheBreak = new ArrayList<>();

        // index calculator due to using auto for loop
        int i = 0;

        for(var s : text.toCharArray()){

            // get first letter
            if(i == 0){
                placesOfTheBreak.add(new PlacesToBreak(s,i));
            }

            // get letter and its place if it is uppercase which indicates break in the text
            if(Character.isUpperCase(s)){
                placesOfTheBreak.add(new PlacesToBreak(s,i + placesOfTheBreak.size() -1)); // make so if uppercase letter is found add so much and remove one to compensate
            }


            // increase the index
            i++;
        }


        StringBuilder stringBuilder = new StringBuilder(text);

        for(var s : placesOfTheBreak){
            if(s.getIndex() != 0) {
                stringBuilder.insert(s.getIndex(), " ");
            }
            else{
                stringBuilder.replace(s.getIndex(),s.getIndex()+1, String.valueOf(Character.toUpperCase(s.getLetter())));
            }
        }



        return String.valueOf(stringBuilder);

    }

    public Component loadingOverlay(String loadingText, UI ui) {
        Div overlay = new Div();
        overlay.addClassName("loading-overlay");

        Div loader = new Div();
        loader.addClassName("modern-loader");

        Span text = new Span(loadingText+ "...");
        text.addClassName("loading-text");

        Button stuckWaiting = new Button("Stuck waiting ? ", e-> reloadPage());
        stuckWaiting.setVisible(false);
        stuckWaiting.addThemeVariants(ButtonVariant.PRIMARY);

        overlay.add(loader, text,stuckWaiting);

        ScheduledExecutorService scheduler =
                Executors.newSingleThreadScheduledExecutor();

        scheduler.schedule(() -> {
            ui.access(() -> {
                stuckWaiting.setVisible(true);
            });

            scheduler.shutdown();

        }, 10, TimeUnit.SECONDS);

        return overlay;
    }


    public String convertMinutesToTimeLong(Object value) {
        long totalMinutes = Long.parseLong(value.toString());

        long hours = totalMinutes / 60;
        long minutes = totalMinutes % 60;

        return hours + "h " + minutes + "m";
    }

    public String convertMinutesToTimeDouble(Double value) {
        double totalMinutes = value;

        long hours = (long) (totalMinutes / 60);
        long minutes = (long) totalMinutes % 60;

        return hours + "h " + minutes + "m";
    }


    public String capitalize(String text) {
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

}
