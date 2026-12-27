package com.example.demo.Pages.ClientPages.Components;

import com.example.demo.DTOS.Client.ProductsClients;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DataLogic {



    public void unPackMultiProductVariantConcat(
            ProductsClients s,
            List<Long> multiVariantIds,
            List<String> multiVariantImages,
            List<Double> multiVariantPrices,
            List<Long> multiVariantDiscounts,
            List<String> multiVariantColor){


        // clear to get fresh data always
            multiVariantIds.clear();
            multiVariantImages.clear();
            multiVariantPrices.clear();
            multiVariantDiscounts.clear();
            multiVariantColor.clear();


            // Unpack ids
            String multiVariantMultiIds = (String) s.getMultiVariantIds();

            if(multiVariantMultiIds != null) {
                multiVariantIds.addAll(Arrays.stream(multiVariantMultiIds.split(","))
                        .map(Long::parseLong)
                        .collect(Collectors.toList()));;
            }

            // Unpack images
            String imagesUnSplit = (String) s.getMultiVariantImages();

            if(imagesUnSplit != null) {
                multiVariantImages.addAll(Arrays.asList(imagesUnSplit.split(",")));
            }

            // Unpack prices

            String pricesUnSplit = (String) s.getMultiVariantPrices();

            if(pricesUnSplit != null){
                multiVariantPrices.addAll(Arrays.stream(pricesUnSplit.split(","))
                        .map(Double::parseDouble)
                        .collect(Collectors.toList()));

                multiVariantPrices.sort(Comparator.reverseOrder());
            }

            String discountUnSplit = (String) s.getMultiVariantDiscounts();

            if(discountUnSplit != null){

                multiVariantDiscounts.addAll(Arrays.stream(discountUnSplit.split(","))
                        .map(Long::parseLong)
                        .collect(Collectors.toList()));

                multiVariantDiscounts.sort(Comparator.reverseOrder());
            }

            // Unpack color

            String colorUnSplit = (String) s.getMultiVariantColors();

            if(colorUnSplit != null){

                multiVariantColor.addAll(Arrays.asList(colorUnSplit.split(",")));

            }




    }


    public void unPackMultiProductVariantSearchFinder(
            ProductsClients s,
            List<String> multiVariantImages,
            List<Double> multiVariantPrices,
            List<Long> multiVariantDiscounts){



        // clear to get fresh data always
        multiVariantImages.clear();
        multiVariantPrices.clear();
        multiVariantDiscounts.clear();





            // Unpack images
            String imagesUnSplit = (String) s.getMultiVariantImages();

            if(imagesUnSplit != null) {
                multiVariantImages.addAll(Arrays.asList(imagesUnSplit.split(",")));
            }

            // Unpack prices

            String pricesUnSplit = (String) s.getMultiVariantPrices();

            if(pricesUnSplit != null){
                multiVariantPrices.addAll(Arrays.stream(pricesUnSplit.split(","))
                        .map(Double::parseDouble)
                        .collect(Collectors.toList()));

                multiVariantPrices.sort(Comparator.reverseOrder());
            }

            // unpack discounts
            String discountUnSplit = (String) s.getMultiVariantDiscounts();

            if(discountUnSplit != null){

                multiVariantDiscounts.addAll(Arrays.stream(discountUnSplit.split(","))
                        .map(Long::parseLong)
                        .collect(Collectors.toList()));

                multiVariantDiscounts.sort(Comparator.reverseOrder());
            }



    }


}
