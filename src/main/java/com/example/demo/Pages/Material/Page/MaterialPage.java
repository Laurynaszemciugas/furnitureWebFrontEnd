package com.example.demo.Pages.Material.Page;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.Common.CurrentFilterDisplay;
import com.example.demo.Common.Logic.CommonGraphs;
import com.example.demo.Common.Logic.InternetScraper.Scraper;
import com.example.demo.Common.Logic.InternetScraper.DisplayScrapedData;
import com.example.demo.Common.Logic.SessionCrafter;
import com.example.demo.Common.Paganation;
import com.example.demo.FilterDTO.Material.MaterialFilterHolder;
import com.example.demo.DTOS.Material.MaterialBriefDto;
import com.example.demo.MainLayouts.Admin.MainLayout;
import com.example.demo.Pages.Material.Page.Components.MaterialBriefExplanations;
import com.example.demo.Pages.Material.Page.Components.MaterialFilters;
import com.example.demo.Pages.Material.Page.Components.MaterialGrid;
import com.example.demo.Pages.Material.Page.Components.MaterialMiniStats;
import com.example.demo.Services.InternetScraping.ScraperService;
import com.example.demo.Services.Material.MaterialService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Route(value = "Materials", layout = MainLayout.class)
public class MaterialPage extends VerticalLayout implements BeforeEnterObserver {


    VerticalLayout verticalLayout = new VerticalLayout();

    VerticalLayout filterMemory = new VerticalLayout();

    CommonComponents commonComponents;
    Common common;
    Paganation paganation;
    MaterialMiniStats materialMiniStats;
    MaterialFilters materialFilters;
    MaterialGrid materialGrid;
    MaterialBriefExplanations materialBriefExplanations;
    MaterialService materialService;
    CurrentFilterDisplay currentFilterDisplay;

    CommonGraphs commonGraphs;

    SessionCrafter sessionCrafter;

    MaterialFilterHolder filterData = new MaterialFilterHolder();

    Div gridHolder = new Div();

    ScraperService scraperService;

    Scraper scraper;
    DisplayScrapedData view;

    public MaterialPage(CommonComponents commonComponents, Common common,MaterialService materialService,Scraper scraper,ScraperService scraperService,CommonGraphs commonGraphs) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.paganation = new Paganation();
        this.materialMiniStats = new MaterialMiniStats(commonComponents,common);
        this.materialFilters = new MaterialFilters(commonComponents,common);
        this.scraperService = scraperService;



        this.scraper = scraper;
        this.view = new DisplayScrapedData(scraper,commonComponents,common,scraperService);

        this.commonGraphs = commonGraphs;
        this.materialGrid = new MaterialGrid(commonComponents,common,materialService,view,scraper,commonGraphs);
        this.materialBriefExplanations = new MaterialBriefExplanations(commonComponents,common);
        this.materialService = materialService;
        this.currentFilterDisplay = new CurrentFilterDisplay(commonComponents,common);

        this.sessionCrafter = new SessionCrafter();

        materialFilters.setCurrentFilterDisplay(currentFilterDisplay);


        setPadding(false);
        setSpacing(false);
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);

        gridHolder.setWidthFull();

        filterMemory.setWidthFull();
        filterMemory.setPadding(false);

        addClassName("animation-page");


    }


    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {

        removeAll();


        filterData = sessionCrafter.extractSession("materialPageFilters",MaterialFilterHolder.class) == null ?
                new MaterialFilterHolder() :
                sessionCrafter.extractSession("materialPageFilters",MaterialFilterHolder.class);


        currentFilterDisplay.preLoadFilters(MaterialFilterHolder.class,"materialPageFilters");

        add(mainLayout());

    }







    public VerticalLayout mainLayout() {
        verticalLayout.setMaxWidth("1650px");
        verticalLayout.getStyle().set("margin-top", "5px");
        //verticalLayout.addClassName("main-island");


        reloadData();




        materialFilters.setMaterialTypeConsumer(e->{
            setNewPage();
            filterData.setMaterialTypeChoice(e);
            loadGridValues();
        });
        materialFilters.setActiveInactiveConsumer(e->{
            setNewPage();
            filterData.setActiveInactive(e);
            loadGridValues();
        });
        materialFilters.setStockAmountConsumer(e->{
            setNewPage();
            filterData.setStockAmountChoice(e);
            loadGridValues();
        });
        materialFilters.setMinThresholdConsumer(e->{
            setNewPage();
            filterData.setMinThresholdChoice(e);
            loadGridValues();
        });
        materialFilters.setUnitPriceConsumer(e->{
            setNewPage();
            filterData.setUnitPriceChoice(e);
            loadGridValues();
        });
        materialFilters.setFromDateConsumer(e->{
            setNewPage();
            filterData.setFromDateChoice(e);
            loadGridValues();
        });
        materialFilters.setToDateConsumer(e->{
            setNewPage();
            filterData.setTodDateChoice(e);
            loadGridValues();
        });
        materialFilters.setStockConsumer(e->{
            setNewPage();
            filterData.setStockChoice(e);
            loadGridValues();
        });
        materialFilters.setPrompConsumer(e->{
            setNewPage();
            filterData.setPromtChoice(e);
            loadGridValues();
        });
        //clear
        materialFilters.setClearFilters(e->{
            setNewPage();
            currentFilterDisplay.clearAllData();
            filterData =  e;
            reloadData();
        });
        //needed
        currentFilterDisplay.setReloadController(e->{
            setNewPage();
            filterData = (MaterialFilterHolder) e;
            loadGridValues();
        });

        materialService.setSuccess(e->{
            reloadData();
        });

        paganation.setOnPageChange(e->{
            e = e-1;
            filterData.setPage(e);
            loadGridValues();
        });


        commonComponents.setPageSelectorConsumer(e->{
            setNewPage();
            filterData.setPageCount(e);
            loadGridValues();
        });



        return  verticalLayout;

    }

    public void reloadData(){



        verticalLayout.removeAll();

        //filterData = new MaterialFilterHolder();

        filterMemory.removeAll();
        filterMemory.add(
                materialBriefExplanations.briefExplanation(),
                materialMiniStats.miniStatHolder(
                        materialService.getMiniStats(common.dateCrafter(0,0,0,0,true),
                                common.dateCrafter(0,1,1,0,true))),
                materialFilters.filters(filterData)

        );




        loadGridValues();


        verticalLayout.add(
                filterMemory,
                gridHolder

        );
    }






    public void loadGridValues(){
        UI ui = UI.getCurrent();
        String jwt = sessionCrafter.extractSession("JWT", String.class);

        gridHolder.removeAll();
        gridHolder.add(
                commonComponents.shimmer(5)
        );

        CompletableFuture
                .supplyAsync(()->{

                    List<MaterialBriefDto> items = materialService.getUserMaterialsList(filterData,jwt);
                    common.timer(250);
                    return items;
                })
                .thenAccept(e->{
                    ui.access(() -> {
                        gridHolder.removeAll();
                        gridHolder.add(gridFilterHolder(e));
                    });
                });


        sessionCrafter.createSession("materialPageFilters",filterData);

        paganation.updateUIFromExternal(filterData.getPage()+1);

    }














    public VerticalLayout gridFilterHolder(List<MaterialBriefDto> filterStuff){
        VerticalLayout v = new VerticalLayout();
        v.getStyle().set("position","relative");
        v.setPadding(false);
        v.setWidthFull();

        v.add(
                materialGrid.gridHolder(filterStuff),
                commonComponents.paganationExpander(filterData.getPageCount()),
                paganation.buttonHolder(Math.toIntExact(materialService.getPageCount(filterData)))

        );

        return v;
    }




    public void setNewPage(){
        filterData.setPage(0);
        paganation.updateUIFromExternal(1);
    }









}
