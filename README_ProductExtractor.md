# Groovy Product Extractor

A comprehensive Groovy script to extract, filter, sort, and export product data from JSON and CSV files.

## Features

- **Extract products from multiple formats:**
  - JSON files (with `products` array or direct array)
  - CSV files (with header row)

- **Powerful filtering options:**
  - Filter by category (case-insensitive partial matching)
  - Filter by price range (min/max)
  - Filter by stock status (in-stock only)

- **Sorting capabilities:**
  - Sort by name, price, or category

- **Export options:**
  - Export to JSON format
  - Export to CSV format
  - Display in console with summary statistics

## Requirements

- Groovy 2.4+ installed
- Input files in supported formats

## Usage

### Basic Syntax

```bash
groovy BasicProductExtractor.groovy [options]
```

### Command Line Options

| Option | Description | Example |
|--------|-------------|---------|
| `--help`, `-h` | Show usage information | `--help` |
| `--json`, `-j` | Extract from JSON file | `--json products.json` |
| `--csv`, `-c` | Extract from CSV file | `--csv data.csv` |
| `--filter-category`, `-f` | Filter by category | `--filter-category electronics` |
| `--price-range`, `-p` | Filter by price range | `--price-range 10.0,100.0` |
| `--in-stock`, `-s` | Show only in-stock products | `--in-stock` |
| `--sort` | Sort by field | `--sort price` |
| `--output`, `-o` | Export to file | `--output results.csv` |

### Examples

#### Extract and display all products from JSON
```bash
groovy BasicProductExtractor.groovy --json sample_products.json
```

#### Extract from CSV and filter by category
```bash
groovy BasicProductExtractor.groovy --csv data.csv --filter-category Electronics
```

#### Filter by price range and export to CSV
```bash
groovy BasicProductExtractor.groovy --json products.json --price-range 50,200 --output filtered.csv
```

#### Complex filtering with sorting
```bash
groovy BasicProductExtractor.groovy --json products.json --filter-category sports --in-stock --sort price --output sports_products.json
```

## Input File Formats

### JSON Format

The script supports two JSON structures:

**Option 1: With products wrapper**
```json
{
  "products": [
    {
      "id": "PROD001",
      "name": "Product Name",
      "price": 29.99,
      "category": "Electronics",
      "description": "Product description",
      "inStock": true
    }
  ]
}
```

**Option 2: Direct array**
```json
[
  {
    "id": "PROD001",
    "name": "Product Name",
    "price": 29.99,
    "category": "Electronics",
    "description": "Product description",
    "inStock": true
  }
]
```

### CSV Format

CSV files should have a header row with the following supported column names:

- `id` or `ID`
- `name`, `Name`, or `product_name`
- `price` or `Price`
- `category` or `Category`
- `description` or `Description`
- `inStock` or `in_stock`

**Example CSV:**
```csv
id,name,price,category,description,inStock
PROD001,Wireless Headphones,79.99,Electronics,High-quality headphones,true
PROD002,Coffee Maker,89.99,Appliances,12-cup coffee maker,false
```

## Output

### Console Display

The script displays extracted products in a formatted table with:
- Product details (ID, name, price, category, description, stock status)
- Summary statistics (total products, in-stock count, categories, price range)

### Export Formats

**JSON Export:**
```json
[
  {
    "id": "PROD001",
    "name": "Wireless Headphones",
    "price": 79.99,
    "category": "Electronics",
    "description": "High-quality headphones",
    "inStock": true
  }
]
```

**CSV Export:**
```csv
id,name,price,category,description,inStock
"PROD001","Wireless Headphones",79.99,"Electronics","High-quality headphones",true
```

## Error Handling

The script includes robust error handling for:
- Missing or invalid input files
- Malformed JSON/CSV data
- Invalid price ranges
- Missing required fields

## Sample Files

The repository includes sample data files for testing:

- `sample_products.json` - JSON format with 5 sample products
- `sample_products.csv` - CSV format with 5 sample products

## Advanced Usage

### Chaining Operations

You can chain multiple operations together:

```bash
# Extract → Filter by category → Filter in-stock → Sort → Export
groovy BasicProductExtractor.groovy \
  --json products.json \
  --filter-category electronics \
  --in-stock \
  --sort price \
  --output electronics_instock_sorted.csv
```

### Programmatic Usage

The script can also be used programmatically by importing the `BasicProductExtractorClass`:

```groovy
def extractor = new BasicProductExtractorClass()
extractor.extractFromJson('products.json')
         .filterByCategory('Electronics')
         .filterInStock()
         .sortBy('price')
         .exportToCsv('results.csv')
         .getSummary()
```

## Troubleshooting

### Common Issues

1. **"Command not found: groovy"**
   - Install Groovy: `sudo apt-get install groovy` (Ubuntu/Debian)

2. **"File not found" errors**
   - Ensure input files exist and paths are correct
   - Use absolute paths if needed

3. **Empty results**
   - Check that your filters aren't too restrictive
   - Verify input file format matches expected structure

4. **Price range not working**
   - Ensure price range format is correct: `min,max`
   - Use decimal notation: `10.0,100.0`

## License

This script is provided as-is for educational and practical use.