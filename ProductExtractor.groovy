#!/usr/bin/env groovy

@Grab('org.apache.commons:commons-csv:1.9.0')
@Grab('mysql:mysql-connector-java:8.0.33')

import groovy.json.JsonSlurper
import groovy.json.JsonBuilder
import groovy.xml.XmlSlurper
import groovy.sql.Sql
import org.apache.commons.csv.*
import java.sql.DriverManager

/**
 * ProductExtractor - A comprehensive Groovy script to extract products from various data sources
 * Supports JSON, CSV, XML files and MySQL databases
 */
class ProductExtractorClass {
    
    def products = []
    
    /**
     * Extract products from JSON file
     * Expected JSON structure: {"products": [{"id": 1, "name": "Product Name", "price": 29.99, ...}]}
     */
    def extractFromJson(String filePath) {
        println "Extracting products from JSON file: ${filePath}"
        
        try {
            def jsonSlurper = new JsonSlurper()
            def jsonData = jsonSlurper.parse(new File(filePath))
            
            if (jsonData.products) {
                jsonData.products.each { product ->
                    products << [
                        id: product.id ?: 'N/A',
                        name: product.name ?: 'Unknown',
                        price: product.price ?: 0.0,
                        category: product.category ?: 'Uncategorized',
                        description: product.description ?: '',
                        inStock: product.inStock ?: false
                    ]
                }
            } else if (jsonData instanceof List) {
                // Handle array of products directly
                jsonData.each { product ->
                    products << [
                        id: product.id ?: 'N/A',
                        name: product.name ?: 'Unknown',
                        price: product.price ?: 0.0,
                        category: product.category ?: 'Uncategorized',
                        description: product.description ?: '',
                        inStock: product.inStock ?: false
                    ]
                }
            }
            
            println "Successfully extracted ${products.size()} products from JSON"
        } catch (Exception e) {
            println "Error extracting from JSON: ${e.message}"
        }
        
        return this
    }
    
    /**
     * Extract products from CSV file
     * Expected CSV headers: id,name,price,category,description,inStock
     */
    def extractFromCsv(String filePath) {
        println "Extracting products from CSV file: ${filePath}"
        
        try {
            def format = CSVFormat.DEFAULT.withFirstRecordAsHeader()
            def parser = CSVParser.parse(new FileReader(filePath), format)
            
            parser.forEach { record ->
                products << [
                    id: record.get("id") ?: record.get("ID") ?: 'N/A',
                    name: record.get("name") ?: record.get("Name") ?: record.get("product_name") ?: 'Unknown',
                    price: parseDouble(record.get("price") ?: record.get("Price") ?: "0.0"),
                    category: record.get("category") ?: record.get("Category") ?: 'Uncategorized',
                    description: record.get("description") ?: record.get("Description") ?: '',
                    inStock: parseBoolean(record.get("inStock") ?: record.get("in_stock") ?: "false")
                ]
            }
            
            println "Successfully extracted ${products.size()} products from CSV"
        } catch (Exception e) {
            println "Error extracting from CSV: ${e.message}"
        }
        
        return this
    }
    
    /**
     * Extract products from XML file
     * Expected XML structure: <products><product><id>1</id><name>Product Name</name>...</product></products>
     */
    def extractFromXml(String filePath) {
        println "Extracting products from XML file: ${filePath}"
        
        try {
            def xml = new XmlSlurper().parse(new File(filePath))
            
            xml.product.each { product ->
                products << [
                    id: product.id.text() ?: 'N/A',
                    name: product.name.text() ?: 'Unknown',
                    price: parseDouble(product.price.text() ?: "0.0"),
                    category: product.category.text() ?: 'Uncategorized',
                    description: product.description.text() ?: '',
                    inStock: parseBoolean(product.inStock.text() ?: "false")
                ]
            }
            
            println "Successfully extracted ${products.size()} products from XML"
        } catch (Exception e) {
            println "Error extracting from XML: ${e.message}"
        }
        
        return this
    }
    
    /**
     * Extract products from MySQL database
     */
    def extractFromDatabase(String host, String database, String username, String password, String tableName = 'products') {
        println "Extracting products from MySQL database: ${database}.${tableName}"
        
        try {
            def url = "jdbc:mysql://${host}:3306/${database}?useSSL=false&allowPublicKeyRetrieval=true"
            def sql = Sql.newInstance(url, username, password, "com.mysql.cj.jdbc.Driver")
            
            def query = "SELECT * FROM ${tableName}"
            sql.eachRow(query) { row ->
                products << [
                    id: row.id ?: 'N/A',
                    name: row.name ?: row.product_name ?: 'Unknown',
                    price: row.price ?: 0.0,
                    category: row.category ?: 'Uncategorized',
                    description: row.description ?: '',
                    inStock: row.inStock ?: row.in_stock ?: false
                ]
            }
            
            sql.close()
            println "Successfully extracted ${products.size()} products from database"
        } catch (Exception e) {
            println "Error extracting from database: ${e.message}"
        }
        
        return this
    }
    
    /**
     * Filter products by category
     */
    def filterByCategory(String category) {
        products = products.findAll { it.category.toLowerCase().contains(category.toLowerCase()) }
        println "Filtered to ${products.size()} products in category: ${category}"
        return this
    }
    
    /**
     * Filter products by price range
     */
    def filterByPriceRange(double minPrice, double maxPrice) {
        products = products.findAll { it.price >= minPrice && it.price <= maxPrice }
        println "Filtered to ${products.size()} products in price range: \$${minPrice} - \$${maxPrice}"
        return this
    }
    
    /**
     * Filter products that are in stock
     */
    def filterInStock() {
        products = products.findAll { it.inStock }
        println "Filtered to ${products.size()} products that are in stock"
        return this
    }
    
    /**
     * Sort products by name, price, or category
     */
    def sortBy(String field) {
        products = products.sort { it[field] }
        println "Sorted ${products.size()} products by ${field}"
        return this
    }
    
    /**
     * Export products to JSON file
     */
    def exportToJson(String outputPath) {
        try {
            def json = new JsonBuilder(products)
            new File(outputPath).text = json.toPrettyString()
            println "Exported ${products.size()} products to JSON: ${outputPath}"
        } catch (Exception e) {
            println "Error exporting to JSON: ${e.message}"
        }
        return this
    }
    
    /**
     * Export products to CSV file
     */
    def exportToCsv(String outputPath) {
        try {
            def csv = new StringBuilder()
            csv.append("id,name,price,category,description,inStock\n")
            
            products.each { product ->
                csv.append("\"${product.id}\",\"${product.name}\",${product.price},\"${product.category}\",\"${product.description}\",${product.inStock}\n")
            }
            
            new File(outputPath).text = csv.toString()
            println "Exported ${products.size()} products to CSV: ${outputPath}"
        } catch (Exception e) {
            println "Error exporting to CSV: ${e.message}"
        }
        return this
    }
    
    /**
     * Display products in console
     */
    def displayProducts() {
        println "\n=== EXTRACTED PRODUCTS (${products.size()}) ==="
        println "-" * 80
        
        products.eachWithIndex { product, index ->
            println "Product ${index + 1}:"
            println "  ID: ${product.id}"
            println "  Name: ${product.name}"
            println "  Price: \$${product.price}"
            println "  Category: ${product.category}"
            println "  Description: ${product.description}"
            println "  In Stock: ${product.inStock}"
            println "-" * 40
        }
        
        return this
    }
    
    /**
     * Get summary statistics
     */
    def getSummary() {
        if (products.isEmpty()) {
            println "No products found."
            return this
        }
        
        def totalProducts = products.size()
        def inStockCount = products.count { it.inStock }
        def categories = products.collect { it.category }.unique()
        def avgPrice = products.sum { it.price } / totalProducts
        def minPrice = products.min { it.price }.price
        def maxPrice = products.max { it.price }.price
        
        println "\n=== PRODUCT SUMMARY ==="
        println "Total Products: ${totalProducts}"
        println "In Stock: ${inStockCount}"
        println "Out of Stock: ${totalProducts - inStockCount}"
        println "Categories: ${categories.join(', ')}"
        println "Average Price: \$${String.format('%.2f', avgPrice)}"
        println "Price Range: \$${minPrice} - \$${maxPrice}"
        println "========================"
        
        return this
    }
    
    // Helper methods
    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.toString())
        } catch (Exception e) {
            return 0.0
        }
    }
    
    private boolean parseBoolean(String value) {
        return value.toString().toLowerCase() in ['true', '1', 'yes', 'y']
    }
}

// Example usage and CLI interface
def cli = new CliBuilder(usage: 'ProductExtractor.groovy [options]')
cli.with {
    h longOpt: 'help', 'Show usage information'
    j longOpt: 'json', args: 1, argName: 'file', 'Extract from JSON file'
    c longOpt: 'csv', args: 1, argName: 'file', 'Extract from CSV file'
    x longOpt: 'xml', args: 1, argName: 'file', 'Extract from XML file'
    d longOpt: 'database', args: 4, argName: 'host,database,username,password', 'Extract from MySQL database'
    t longOpt: 'table', args: 1, argName: 'name', 'Database table name (default: products)'
    f longOpt: 'filter-category', args: 1, argName: 'category', 'Filter by category'
    p longOpt: 'price-range', args: 2, argName: 'min,max', 'Filter by price range'
    s longOpt: 'in-stock', 'Filter products that are in stock'
    o longOpt: 'output', args: 1, argName: 'file', 'Output file (JSON or CSV based on extension)'
    sort longOpt: 'sort', args: 1, argName: 'field', 'Sort by field (name, price, category)'
}

def options = cli.parse(args)

if (!options || options.h) {
    cli.usage()
    println "\nExamples:"
    println "  groovy ProductExtractor.groovy --json products.json --output extracted.csv"
    println "  groovy ProductExtractor.groovy --csv data.csv --filter-category electronics --in-stock"
    println "  groovy ProductExtractor.groovy --database localhost,mydb,user,pass --price-range 10.0,100.0"
    return
}

// Create extractor instance
def extractor = new ProductExtractorClass()

// Extract from specified source
if (options.j) {
    extractor.extractFromJson(options.j)
} else if (options.c) {
    extractor.extractFromCsv(options.c)
} else if (options.x) {
    extractor.extractFromXml(options.x)
} else if (options.d) {
    def dbParams = options.d.split(',')
    if (dbParams.length == 4) {
        def tableName = options.t ?: 'products'
        extractor.extractFromDatabase(dbParams[0], dbParams[1], dbParams[2], dbParams[3], tableName)
    } else {
        println "Error: Database option requires 4 parameters: host,database,username,password"
        return
    }
} else {
    println "Error: Please specify a data source (--json, --csv, --xml, or --database)"
    return
}

// Apply filters
if (options.f) {
    extractor.filterByCategory(options.f)
}

if (options.p) {
    def priceRange = options.p.split(',')
    if (priceRange.length == 2) {
        extractor.filterByPriceRange(Double.parseDouble(priceRange[0]), Double.parseDouble(priceRange[1]))
    }
}

if (options.s) {
    extractor.filterInStock()
}

// Sort if requested
if (options.sort) {
    extractor.sortBy(options.sort)
}

// Output results
if (options.o) {
    if (options.o.toLowerCase().endsWith('.json')) {
        extractor.exportToJson(options.o)
    } else if (options.o.toLowerCase().endsWith('.csv')) {
        extractor.exportToCsv(options.o)
    } else {
        println "Warning: Output file extension not recognized, defaulting to JSON"
        extractor.exportToJson(options.o)
    }
} else {
    extractor.displayProducts()
}

// Show summary
extractor.getSummary()