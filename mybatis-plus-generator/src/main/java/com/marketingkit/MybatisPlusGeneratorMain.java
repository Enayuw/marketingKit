package com.marketingkit;


import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.config.*;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.keywords.MySqlKeyWordsHandler;

import java.util.Collections;

public class MybatisPlusGeneratorMain {

    private static String outPath = "E://marketingkit/mybatis-plus-generator/";

    private static String xmlPath = outPath.concat("mapper/");

    private static String url = "jdbc:mysql://tidb-pre.brapp.com:4000/marketing_link?useUnicode=true&characterEncoding=UTF-8";

    private static final DataSourceConfig DATA_SOURCE_CONFIG = new DataSourceConfig
            .Builder(url, "u_pd_m_link", "ugloy2XuytDull8K7B+V")
            .schema("marketing_link")
            .keyWordsHandler(new MySqlKeyWordsHandler())
//            .typeConvertHandler((globalConfig, typeRegistry, metaInfo) -> {
//                // Compatible with old version, convert to Integer
//                if (JdbcType.TINYINT == metaInfo.getJdbcType()) {
//                    return DbColumnType.INTEGER;
//                }
//                return typeRegistry.getColumnType(metaInfo);
//            })
            .build();

    public static void main(String[] args) {
        GlobalConfig globalConfig = new GlobalConfig.Builder()
                .outputDir(outPath)
                .author("DEFAULT")
                .dateType(DateType.TIME_PACK)
                .commentDate("yyyy-MM-dd")
                .build();

        // Package configuration
        PackageConfig packageConfig = new PackageConfig.Builder()
                .parent("com.marketingkit.linkgo")
                .moduleName("infrastructure")
                .entity("db.po")
                .service("db.service")
                .serviceImpl("db.service.impl")
                .mapper("db.mapper")
                .xml("mapper.xml")
                .pathInfo(Collections.singletonMap(OutputFile.xml, xmlPath))
                .build();

        //Strategy (table) configuration
        StrategyConfig strategyConfig = new StrategyConfig.Builder()
                .enableCapitalMode()
                .enableSkipView()
                .disableSqlFilter()
//                .notLikeTable(new LikeTable("BATCH_", SqlLike.LEFT))
//                .addExclude("^(b_marketing)+.*_+\\d+$|^(b_marketing)+.*_+\\d+_+.*$"
//                        ,"(b_ttl_record)+.*|(b_test_1111){1}|(data_test)+.*|(tt_load_xc_20231227){1}|(tmp_test_transcation){1}"
//                        ,"t","t1")
                .addInclude("b_short_link_visit_log")
                .addTablePrefix("b_")
                .build();


        //Strategy (entity) configuration
        strategyConfig.entityBuilder()
                .naming(NamingStrategy.underline_to_camel)
                .columnNaming(NamingStrategy.underline_to_camel)
                //.addTableFills(new Column("create_time", FieldFill.INSERT))
                //.addTableFills(new Column("update_time", FieldFill.INSERT_UPDATE))
                .formatFileName("%sPO");

        AutoGenerator generator = new AutoGenerator(DATA_SOURCE_CONFIG);
        generator.strategy(strategyConfig);
        generator.global(globalConfig);
        generator.packageInfo(packageConfig);
        generator.execute();
    }
}