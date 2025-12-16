package com.marketingkit.linkgo.infrastructure.service.location;

import com.marketingkit.linkgo.domain.location.dto.GeoLiteCityBlock;
import com.marketingkit.linkgo.domain.location.dto.GeoLiteCityLocation;
import com.marketingkit.linkgo.domain.location.enums.LocationType;
import com.marketingkit.linkgo.domain.location.service.GeoLocationDBService;
import com.marketingkit.linkgo.infrastructure.db.mapper.GeoBlocksIpv4Mapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.GeoLocationMapper;
import com.marketingkit.linkgo.infrastructure.db.mapper.GeoTranslationPairsMapper;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName GeoLocationDBServiceImpl
 * @Date 2025/10/28
 */
@Slf4j
@Service
public class GeoLocationDBServiceImpl implements GeoLocationDBService {

    @Resource
    private GeoLocationMapper geoLocationMapper;

    @Resource
    private GeoBlocksIpv4Mapper geoBlocksIpv4Mapper;

    @Resource
    private GeoTranslationPairsMapper geoTranslationPairsMapper;

    /**
     * Import GeoLite2 city location data
     * @param locationsFilePath Location CSV file path
     * @param blocksFilePath IP blocks CSV file path
     */
    @Override
    public void importGeoLite2CityData(String locationsFilePath, String blocksFilePath) {
        log.info("Starting to import GeoLite2 city data from locations: {}, blocks: {}",
                locationsFilePath, blocksFilePath);

        try {
            // 1. First import location information (main table)
            log.info("Step 1: Importing city locations...");
            List<GeoLiteCityLocation> locations = readCityLocations(locationsFilePath);
            insertGeoLiteCityLocation(locations);
            log.info("Successfully imported {} city locations", locations.size());

            // 2. Then import IP block information (foreign key association)
            log.info("Step 2: Importing IP blocks...");
            List<GeoLiteCityBlock> blocks = readCityBlocks(blocksFilePath);
            insertGeoLiteCityBlock(blocks);
            log.info("Successfully imported {} IP blocks", blocks.size());

            log.info("GeoLite2 city data import completed successfully!");

        } catch (Exception e) {
            log.error("Failed to import GeoLite2 city data", e);
            throw new RuntimeException("GeoLite2 city data import failed", e);
        }
    }

    public void insertGeoLiteCityBlock(List<GeoLiteCityBlock> geoLiteCityBlockList) {
        if (geoLiteCityBlockList == null || geoLiteCityBlockList.isEmpty()) {
            log.warn("GeoLiteCityBlock list is empty, skip insertion");
            return;
        }

        log.info("Starting to insert {} GeoLiteCityBlock records", geoLiteCityBlockList.size());

        // Calculate IP range for each block
        for (GeoLiteCityBlock block : geoLiteCityBlockList) {
            block.calculateIpRange();
        }

        // Batch insert to avoid memory overflow and overly long SQL statements
        int batchSize = 1000;
        int totalSize = geoLiteCityBlockList.size();
        int processedCount = 0;

        for (int i = 0; i < totalSize; i += batchSize) {
            int endIndex = Math.min(i + batchSize, totalSize);
            List<GeoLiteCityBlock> batch = geoLiteCityBlockList.subList(i, endIndex);

            try {
                int insertedCount = geoBlocksIpv4Mapper.batchInsert(batch);
                processedCount += insertedCount;
                log.info("Batch inserted {} GeoLiteCityBlock records, progress: {}/{}",
                        insertedCount, processedCount, totalSize);
            } catch (Exception e) {
                log.error("Failed to insert GeoLiteCityBlock batch starting at index {}", i, e);
                throw e;
            }
        }

        log.info("Successfully inserted {} GeoLiteCityBlock records", processedCount);
    }

    public void insertGeoLiteCityLocation(List<GeoLiteCityLocation> geoLiteCityLocationList) {
        if (geoLiteCityLocationList == null || geoLiteCityLocationList.isEmpty()) {
            log.warn("GeoLiteCityLocation list is empty, skip insertion");
            return;
        }

        log.info("Starting to insert {} GeoLiteCityLocation records", geoLiteCityLocationList.size());

        // Batch insert to avoid memory overflow and overly long SQL statements
        int batchSize = 1000;
        int totalSize = geoLiteCityLocationList.size();
        int processedCount = 0;

        for (int i = 0; i < totalSize; i += batchSize) {
            int endIndex = Math.min(i + batchSize, totalSize);
            List<GeoLiteCityLocation> batch = geoLiteCityLocationList.subList(i, endIndex);

            try {
                int insertedCount = geoLocationMapper.batchInsert(batch);
                processedCount += insertedCount;
                log.info("Batch inserted {} GeoLiteCityLocation records, progress: {}/{}",
                        insertedCount, processedCount, totalSize);
            } catch (Exception e) {
                log.error("Failed to insert GeoLiteCityLocation batch starting at index {}", i, e);
                throw e;
            }
        }

        log.info("Successfully inserted {} GeoLiteCityLocation records", processedCount);
    }

    public static List<GeoLiteCityBlock> readCityBlocks(String filePath) {
        List<GeoLiteCityBlock> blocks = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] nextLine;
            boolean isFirstLine = true;

            while ((nextLine = reader.readNext()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header row
                }

                GeoLiteCityBlock block = new GeoLiteCityBlock();
                block.setNetwork(nextLine[0]);
                block.setGeonameId(parseLong(nextLine[1]));
                block.setRegisteredCountryGeonameId(parseLong(nextLine[2]));
                block.setRepresentedCountryGeonameId(parseLong(nextLine[3]));
                block.setIsAnonymousProxy(parseBoolean(nextLine[4]));
                block.setIsSatelliteProvider(parseBoolean(nextLine[5]));
                block.setPostalCode(nextLine[6]);
                block.setLatitude(parseDouble(nextLine[7]));
                block.setLongitude(parseDouble(nextLine[8]));
                block.setAccuracyRadius(parseInt(nextLine[9]));

                blocks.add(block);
            }
        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException(e);
        }

        return blocks;
    }

    public static List<GeoLiteCityLocation> readCityLocations(String filePath){
        List<GeoLiteCityLocation> locations = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] nextLine;
            boolean isFirstLine = true;

            while ((nextLine = reader.readNext()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header row
                }

                GeoLiteCityLocation location = new GeoLiteCityLocation();
                location.setGeonameId(parseLong(nextLine[0]));
                location.setLocaleCode(nextLine[1]);
                location.setContinentCode(nextLine[2]);
                location.setContinentName(nextLine[3]);
                location.setCountryIsoCode(nextLine[4]);
                location.setCountryName(nextLine[5]);
                location.setSubdivision1IsoCode(nextLine[6]);
                location.setSubdivision1Name(nextLine[7]);
                location.setSubdivision2IsoCode(nextLine[8]);
                location.setSubdivision2Name(nextLine[9]);
                location.setCityName(nextLine[10]);
                location.setMetroCode(nextLine[11]);
                location.setTimeZone(nextLine[12]);
                location.setIsInEuropeanUnion(parseBoolean(nextLine[13]));

                locations.add(location);
            }
        }catch (IOException | CsvValidationException e) {
            throw new RuntimeException(e);
        }

        return locations;
    }

    private static Long parseLong(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Integer parseInt(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Boolean parseBoolean(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return "1".equals(value);
    }

    @Override
    public GeoLiteCityLocation getLocationByIp(String ipAddress) {
        if (ipAddress == null || ipAddress.trim().isEmpty()) {
            return null;
        }

        try {
            // Convert IP address to long integer
            long ipLong = ipToLong(ipAddress);
            
            // Query IP address block
            GeoLiteCityBlock block = geoBlocksIpv4Mapper.findByIp(ipLong);
            if (block == null || block.getGeonameId() == null) {
                log.warn("No IP block found for IP: {}", ipAddress);
                return null;
            }
            
            // Query location information by geonameId
            GeoLiteCityLocation location = geoLocationMapper.findByGeonameId(block.getGeonameId());
            if (location == null) {
                log.warn("No location found for geonameId: {}", block.getGeonameId());
                return null;
            }
            
            log.debug("Successfully found location for IP {}: {}", ipAddress, location);
            return location;
            
        } catch (Exception e) {
            log.error("Error occurred while querying location for IP: {}", ipAddress, e);
            return null;
        }
    }

    /**
     * Convert IP address string to long integer
     * @param ip IP address string
     * @return Long integer IP address
     */
    private long ipToLong(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid IP address format: " + ip);
        }

        long result = 0;
        for (int i = 0; i < 4; i++) {
            int octet = Integer.parseInt(parts[i]);
            if (octet < 0 || octet > 255) {
                throw new IllegalArgumentException("Invalid IP address octet: " + octet);
            }
            result |= ((long) octet) << (8 * (3 - i));
        }

        return result & 0xFFFFFFFFL;
    }

    @Override
    public String translate(LocationType type, String input){
        if (StringUtils.isBlank(input) || type == null) {
            return input;
        }
        String chineseName = geoTranslationPairsMapper.selectChineseName(input, type.getCode());
        if (StringUtils.isNotBlank(chineseName)){
            return chineseName;
        }else {
            return input;
        }
    }
}
