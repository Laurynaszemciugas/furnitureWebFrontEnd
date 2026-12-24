package com.example.demo.Pages.Products.ProductAdd.Page;


import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.ObjectConverter;
import com.example.demo.DTOS.BreadCrums.BreadCrumsDto;
import com.example.demo.DTOS.Common.CommonImagesData;
import com.example.demo.Entity.Product;
import com.example.demo.MainLayouts.Admin.MainLayout;
import com.example.demo.Common.Logic.ComponentImagesUploadHandler;
import com.example.demo.Pages.Products.Components.ProductEditRightSideFields;
import com.example.demo.Common.ReviewCrafter;
import com.example.demo.Services.AI.AIService;
import com.example.demo.Services.CommonService.CommonService;
import com.example.demo.Services.Material.MaterialService;
import com.example.demo.Services.ProductAdd.ProductAddService;
import com.example.demo.Services.Products.ProductService;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;

@Route(value = "ProductsAdd", layout = MainLayout.class)
public class ProductsAdd extends VerticalLayout implements BeforeEnterObserver {



    CommonComponents commonComponents;
    Common common;
    CommonService commonService;
    ProductAddService productAddService;
    MaterialService materialService;

    ObjectConverter objectConverter;


    ProductEditRightSideFields productEditRightSideFields;
    ComponentImagesUploadHandler productEditImage;
    ReviewCrafter reviewCrafter;

    ProductService productService;


    AIService aiService;

    public ProductsAdd(CommonComponents commonComponents,
                       Common common,
                       CommonService commonService,
                       ProductAddService productAddService,
                       ObjectConverter objectConverter,
                       MaterialService materialService,
                       AIService aiService,
                       ProductService productService) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.commonService = commonService;
        this.productAddService = productAddService;
        this.objectConverter = objectConverter;

        this.aiService = aiService;
        this.productService = productService;


        this.productEditRightSideFields = new ProductEditRightSideFields(commonComponents,common,commonService,objectConverter,materialService,aiService,productService);
        this.productEditImage = new ComponentImagesUploadHandler(commonComponents,common);
        this.reviewCrafter = new ReviewCrafter(commonComponents,common,productService);

        this.productEditRightSideFields.setProductEditImage(this.productEditImage);

        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(Alignment.CENTER);


        addClassName("animation-page");


    }


    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {

        removeAll();


        add(mainLayout());

    }

    public VerticalLayout mainLayout() {
        VerticalLayout verticalLayout = new VerticalLayout();
        verticalLayout.setMaxWidth("1650px");

        verticalLayout.getStyle().set("margin-top", "5px");

        productEditRightSideFields.setConsumer(e->{
                productAddService.addNewOrder(e);
        });

        verticalLayout.add(
                commonComponents.breadCrums(new BreadCrumsDto("Products", "Products/1"),new BreadCrumsDto("Add new product", "ProductsAdd")),
                productEditRightSideFields.briefPageExplanation("Add new product"),
                joinImagesInfo());

        return verticalLayout;
    }


    public HorizontalLayout joinImagesInfo(){
        HorizontalLayout h =new HorizontalLayout();
        h.setWidthFull();

        h.getStyle().set("flex-wrap","wrap");
        h.getStyle().set("overflow","hidden");

        //make an empty field
        Product sharedProductInstance = new Product();
        List<CommonImagesData> commonImagesData = new ArrayList<>();

        HorizontalLayout images = productEditImage.images(commonImagesData);


        Div holder = new Div(images,
                productEditImage.uploadStuff(),
                reviewCrafter.commentsHolder(sharedProductInstance.getComments()));
        VerticalLayout fields = productEditRightSideFields.rightSide(sharedProductInstance);
        fields.addClassName("fromRightToLeft");

        holder.addClassName("fromLeftToRight");

        h.add(holder,fields);
        h.expand(fields);


        return h;
    }



















}
