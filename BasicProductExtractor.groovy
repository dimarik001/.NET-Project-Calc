#!/usr/bin/env groovy

import groovy.json.JsonSlurper
import groovy.json.JsonBuilder

/**
 * BasicProductExtractor - A simple Groovy script to extract products from JSON and CSV files
 */
class BasicProductExtractorClass {
    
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
     * Extract products from CSV file (simple implementation)
     * Expected CSV headers: id,name,price,category,description,inStock
     */
    def extractFromCsv(String filePath) {
        println "Extracting products from CSV file: ${filePath}"
        
        try {
            def lines = new File(filePath).readLines()
            if (lines.isEmpty()) {
                println "CSV file is empty"
                return this
            }
            
            def headers = lines[0].split(',').collect { it.trim().replaceAll('"', '') }
            
            for (int i = 1; i < lines.size(); i++) {
                def values = parseCSVLine(lines[i])
                def product = [:]
                
                headers.eachWithIndex { header, index ->
                    if (index < values.size()) {
                        product[header] = values[index]
                    }
                }
                
                products << [
                    id: product.id ?: product.ID ?: 'N/A',
                    name: product.name ?: product.Name ?: product.product_name ?: 'Unknown',
                    price: parseDouble(product.price ?: product.Price ?: "0.0"),
                    category: product.category ?: product.Category ?: 'Uncategorized',
                    description: product.description ?: product.Description ?: '',
                    inStock: parseBoolean(product.inStock ?: product.in_stock ?: "false")
                ]
            }
            
            println "Successfully extracted ${products.size()} products from CSV"
        } catch (Exception e) {
            println "Error extracting from CSV: ${e.message}"
        }
        
        return this
    }
    
    /**
     * Parse a CSV line handling quoted values
     */
    private def parseCSVLine(String line) {
        def values = []
        def current = new StringBuilder()
        def inQuotes = false
        
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes
            } else if (c == ',' && !inQuotes) {
                values << current.toString().trim()
                current = new StringBuilder()
            } else {
                current.append(c)
            }
        }
        values << current.toString().trim()
        
        return values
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
def cli = new CliBuilder(usage: 'BasicProductExtractor.groovy [options]')
cli.with {
    h longOpt: 'help', 'Show usage information'
    j longOpt: 'json', args: 1, argName: 'file', 'Extract from JSON file'
    c longOpt: 'csv', args: 1, argName: 'file', 'Extract from CSV file'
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
    println "  groovy BasicProductExtractor.groovy --json products.json --output extracted.csv"
    println "  groovy BasicProductExtractor.groovy --csv data.csv --filter-category electronics --in-stock"
    println "  groovy BasicProductExtractor.groovy --json products.json --price-range 10.0,100.0 --sort price"
    return
}

// Create extractor instance
def extractor = new BasicProductExtractorClass()

// Extract from specified source
if (options.j) {
    extractor.extractFromJson(options.j)
} else if (options.c) {
    extractor.extractFromCsv(options.c)
} else {
    println "Error: Please specify a data source (--json or --csv)"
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