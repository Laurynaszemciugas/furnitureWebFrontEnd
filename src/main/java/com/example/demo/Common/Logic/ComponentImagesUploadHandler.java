package com.example.demo.Common.Logic;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.InternetScraper.ImagesScraper.ImageScraper;
import com.example.demo.Common.Logic.InternetScraper.ImagesScraper.ImageScraperView;
import com.example.demo.DTOS.Common.CommonImagesData;
import com.example.demo.Enums.ImageLogic;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.InMemoryUploadHandler;
import com.vaadin.flow.server.streams.UploadHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;


public class ComponentImagesUploadHandler {

    CommonComponents commonComponents;
    Common common;




    // set mainfound image boolean value to make only one main image
    boolean mainFound;

    // main image component
    Image mainImage = new Image("No_picture.png", "Product image");

    // all images saved here
    List<CommonImagesData> imagesDataList = new ArrayList<>();

    List<CommonImagesData> newUploadedImages = new ArrayList<>();

    // mini images nonMain go here
    VerticalLayout feedLayout = new VerticalLayout();




    // just a tripwire that says to controller hey i got updlaoded
    private Consumer<List<CommonImagesData>> listConsumer = list -> {};
    private Consumer<List<CommonImagesData>> mainChange = list -> {};



    ImageScraperView imageScraperView;

    ImageScraper imageScraper;


    public ComponentImagesUploadHandler(CommonComponents commonComponents, Common common) {
        this.commonComponents = commonComponents;
        this.common = common;

        this.imageScraperView = new ImageScraperView(commonComponents,common);
        this.imageScraper = new ImageScraper();



        mainFound = false;


    }




    public void setListConsumer(Consumer<List<CommonImagesData>> listConsumer){
        this.listConsumer = listConsumer;
    }
    public void setMainChange(Consumer<List<CommonImagesData>> mainChange){
        this.mainChange = mainChange;
    }



    // load data this is for method not for user
    private void loadData(List<CommonImagesData> commonImagesData, boolean reset){

        if(reset) {
            reset();
        }

        if(commonImagesData != null && !commonImagesData.isEmpty()) {
            mainFound = true;
            imagesDataList.addAll(commonImagesData);


            addExistingImages();
        }

    }


    public void addImage(String url){
        feedLayout.add(createImage(null,"png",null,url));
        CommonImagesData imagesData = new CommonImagesData();
        imagesData.setUuId(UUID.randomUUID().toString());
        imagesData.setImageName("Taken from internet");
        imagesData.setImageLogic(ImageLogic.NonMain);
        imagesData.setImageUrl(url);
        imagesData.setImageType("Internet");

        imagesDataList.add(imagesData);

        listConsumer.accept(imagesDataList);
    }

    // returns horizontal layout of the images such as main image the bigger one and smaller ones or not NonMain ones
    public HorizontalLayout images(List<CommonImagesData> commonImagesData) {

        reset();

        //addImage();
        HorizontalLayout holder = new HorizontalLayout();
        VerticalLayout imageHolder = new VerticalLayout();



        Button picturesScraper = commonComponents.normalThemeButtonNoNavigate("Get images",ButtonVariant.LUMO_PRIMARY);
        picturesScraper.setPrefixComponent(commonComponents.iconCrafter(VaadinIcon.CLOUD_DOWNLOAD,"25px","white"));
        picturesScraper.getStyle().set("position","absolute").set("left","10px").set("bottom","0px");

        picturesScraper.addClickListener(e->{


            imageScraperView.layout();


        });

        imageScraperView.setImageUrlConsumer(e->{
            addImage(e);
        });


        imageHolder.add(
                picturesScraper
        );


        holder.setPadding(false);
        holder.setSpacing(true);
        holder.setAlignItems(FlexComponent.Alignment.START);
        holder.addClassName("layout-flex");
        holder.getStyle().set("position","relative");


        imageHolder.setPadding(false);
        imageHolder.setSpacing(false);
        imageHolder.setWidth("450px");
        imageHolder.addClassName("island");
        imageHolder.getStyle().set("position","relative");

        Span mainSelected = commonComponents.spanCrafter("Main","stock-badge");
        mainSelected.addClassName("stock-low");
        mainSelected.getStyle().set("position","absolute").set("top","30px").set("right","30px");


        mainImage.setWidthFull();
        mainImage.setHeight("450px");
        mainImage.getStyle()
                .set("border-radius", "10px");


        imageHolder.add(mainImage,mainSelected);


        feedLayout.setPadding(false);
        feedLayout.setSpacing(true);
        feedLayout.setWidthFull();



        Scroller scroller = new Scroller(feedLayout);
        scroller.setWidth("180px");
        scroller.setHeight("484px");
        scroller.addClassName("island");



        loadData(commonImagesData,false);


        holder.add(imageHolder,scroller);


        return holder;
    }

    // add images and sort them from Main and NonMain
    public void addExistingImages(){


        for(var s : imagesDataList){

            if(s.getImageLogic() == ImageLogic.Main){
                if(s.getImageUrl() == null){
                    continue;
                }
                mainImage.setSrc(s.getImageUrl());
                feedLayout.add(createImage(s.getImageData(), s.getImageType(), s.getUuId(),s.getImageUrl()));
            }
            else{
                feedLayout.add(createImage(s.getImageData(), s.getImageType(), s.getUuId(),s.getImageUrl()));
            }
        }
    }



    // handle uploaded images receive data[]
    public VerticalLayout uploadStuff(){
        VerticalLayout verticalLayout = new VerticalLayout();


        InMemoryUploadHandler inMemoryHandler = UploadHandler
                .inMemory((metadata, data) -> {
                    String fileName = metadata.fileName();
                    String mimeType = metadata.contentType();

                    System.out.println("iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii");
                    System.out.println(mimeType);

                    CommonImagesData imagesData = new CommonImagesData();
                    imagesData.setUuId(UUID.randomUUID().toString());
                    imagesData.setImageName(fileName);
                    imagesData.setImageUrl("none");
                    imagesData.setImageType(mimeType);
                    if(!mainFound) {
                        imagesData.setImageLogic(ImageLogic.Main);
                        mainFound = true;
                    }
                    else{
                        imagesData.setImageLogic(ImageLogic.NonMain);
                    }
                    imagesData.setImageData(data);

                    newUploadedImages.add(imagesData);

                });

        Upload upload = new Upload(inMemoryHandler);
        upload.setWidthFull();

        upload.setAcceptedFileTypes("image/png", ".png");

        int maxFileSizeInBytes = 10 * 1024 * 1024;
        upload.setMaxFileSize(maxFileSizeInBytes);



        upload.addAllFinishedListener(e->{
            for(var s : newUploadedImages) {

                if(s.getImageLogic() == ImageLogic.Main) {
                    if (s.getImageData() != null) {
                        String src = common.imageMaker(s.getImageData(),s.getImageType());
                        mainImage.setSrc(src);
                        feedLayout.add(createImage(s.getImageData(), s.getImageType(), s.getUuId(),s.getImageUrl()));
                    }
                }
                else{
                    feedLayout.add(createImage(s.getImageData(),s.getImageType(),s.getUuId(),s.getImageUrl()));
                }
            }

            // add new data to list
            imagesDataList.addAll(newUploadedImages);
            // clear list to avoid dublicates
            newUploadedImages.clear();


            // send data that user put stuff in the uploads
                listConsumer.accept(imagesDataList);
        });


        verticalLayout.add(upload);

        return verticalLayout;
    }


    // create images from bytes if it doesnt exist it new from user
    private VerticalLayout createImage(byte[] data, String mimeType, String id, String url) {




        Button mainSelected = commonComponents.buttonThemeAndIconNoNavigate("", ButtonVariant.PRIMARY, VaadinIcon.TRASH,"White");
        mainSelected.getStyle().set("position","absolute").set("bottom","0").set("right","2px");
        mainSelected.setVisible(false);


        VerticalLayout verticalLayout = new VerticalLayout();
        verticalLayout.setWidthFull();
        verticalLayout.setSpacing(false);
        verticalLayout.setPadding(false);
        verticalLayout.getStyle().set("position","relative");


        String src = "";

        if(data != null && mimeType.equals("Internet")){
            src = url;
        }

        if(data !=null && !mimeType.equals("Internet")) {
            src = common.imageMaker(data,mimeType);
        }
        else{
            src = url;
        }

        Image image = new Image(src, "uploaded image");
        image.setWidthFull();
        image.setHeight("120px");
        image.getStyle()
                .set("border-radius", "10px");


        String finalSrc = src;

        image.addClickListener(e->{
           String currentImage = finalSrc;

           for(var s : imagesDataList){
               if(s.getImageLogic() == ImageLogic.Main){
                   s.setImageLogic(ImageLogic.NonMain);
               }
               if(s.getUuId().equalsIgnoreCase(id)){
                   s.setImageLogic(ImageLogic.Main);

               }


               System.out.println(s.getImageName() + " " + s.getImageLogic() + " " + s.getImageUrl());

           }





            mainImage.setSrc(currentImage);

            mainChange.accept(imagesDataList);


        });

        verticalLayout.add(mainSelected);

        image.addSingleClickListener(e->{
           mainSelected.setVisible(false);
        });
        image.addDoubleClickListener(e->{
            mainSelected.setVisible(true);
        });


        mainSelected.addClickListener(e->{
            verticalLayout.setVisible(false);

            handleRemoveOfImageView(id);

        });


        verticalLayout.add(image);

        return verticalLayout;
    }

    // handle remove image shift main image
    public void handleRemoveOfImageView(String id){
        imagesDataList.removeIf(imageData -> imageData.getUuId().equalsIgnoreCase(id));


        System.out.println("after removing");
        for(var s : imagesDataList){
            System.out.println(s.getImageName() + " " + s.getImageLogic());
        }

        if(!imagesDataList.isEmpty()) {
            boolean mainExists = false;
            for (var s : imagesDataList) {
                if (s.getImageLogic() == ImageLogic.Main) {
                    mainExists = true;
                }
            }
            System.out.println(mainExists);



            if (mainExists == false) {
                imagesDataList.get(0).setImageLogic(ImageLogic.Main);
                if (imagesDataList.get(0).getImageData() == null) {
                    mainImage.setSrc(imagesDataList.get(0).getImageUrl());
                }
                else {
                    String src = common.imageMaker(imagesDataList.get(0).getImageData(),imagesDataList.get(0).getImageType());
                    mainImage.setSrc(src);
                }

            }


        }
        else{
            mainImage.setSrc("No_picture.png");
        }
        listConsumer.accept(imagesDataList);

    }

    // reset all methods
    public void reset(){
        imagesDataList.clear();
        newUploadedImages.clear();
        feedLayout.removeAll();
//        verticalLayout.removeAll();
//        holder.removeAll();
//        imageHolder.removeAll();
        mainImage.setSrc("No_picture.png");
        mainFound = false;
    }










}
