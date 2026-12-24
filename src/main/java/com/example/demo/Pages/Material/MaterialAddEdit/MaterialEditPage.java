package com.example.demo.Pages.Material.MaterialAddEdit;


import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.Logic.InternetScraper.Scraper;
import com.example.demo.Common.Logic.ObjectConverter;
import com.example.demo.Common.Logic.ComponentImagesUploadHandler;
import com.example.demo.DTOS.BreadCrums.BreadCrumsDto;
import com.example.demo.Entity.Materials;
import com.example.demo.MainLayouts.Admin.MainLayout;
import com.example.demo.Pages.Material.MaterialAddEdit.Components.RightSideMaterials;
import com.example.demo.Services.AI.AIService;
import com.example.demo.Services.InternetScraping.ScraperService;
import com.example.demo.Services.Material.MaterialService;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

@Route(value = "MaterialEdit/:item", layout = MainLayout.class)
public class MaterialEditPage extends VerticalLayout implements BeforeEnterObserver {


    // pages required stuff
    CommonComponents commonComponents;
    Common common;
    ComponentImagesUploadHandler productEditImage;
    ObjectConverter objectConverter;
    MaterialService materialService;
    Scraper scraper;
    ScraperService scraperService;


    // classes for the page
    RightSideMaterials rightSideAddMaterials;


    int itemChoice = 0;
    AIService aiService;

    public MaterialEditPage(CommonComponents commonComponents, Common common, ObjectConverter objectConverter, MaterialService materialService,AIService aiService, Scraper scraper,ScraperService scraperService) {
        this.commonComponents = commonComponents;
        this.common = common;

        this.objectConverter = objectConverter;
        this.materialService = materialService;

        this.aiService = aiService;

        this.productEditImage = new ComponentImagesUploadHandler(commonComponents,common);

        this.scraper = scraper;
        this.scraperService = scraperService;
        this.rightSideAddMaterials = new RightSideMaterials(commonComponents,common,materialService,objectConverter,aiService,scraper,scraperService);

        this.rightSideAddMaterials.setProductEditImage(productEditImage);

        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);


        addClassName("animation-page");


    }


    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {

        removeAll();

        int page = Math.toIntExact( Integer.parseInt(beforeEnterEvent.getRouteParameters().get("item").orElse(null)));

        this.itemChoice  = page;

        add(mainLayout());


    }









    public VerticalLayout mainLayout() {


        VerticalLayout verticalLayout = new VerticalLayout();
        verticalLayout.setMaxWidth("1650px");
        verticalLayout.getStyle().set("margin-top", "5px");


        Materials mat = new Materials();
        mat.setMaterialName("zaza");


        rightSideAddMaterials.setMaterialsConsumer(e->{
            materialService.editProduct(e);
        });


        verticalLayout.add(
                commonComponents.breadCrums(new BreadCrumsDto("Materials", "Materials"),new BreadCrumsDto("Edit material", null)),
                rightSideAddMaterials.briefExplanation("Edit existing Material","Save"),
                rightSideAddMaterials.leftRighJoin(materialService.getMaterial((long) itemChoice))
        );

        return verticalLayout;
    }



}
