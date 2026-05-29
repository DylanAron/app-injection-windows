use anyhow::{Context, Result};
use clap::Parser;
use regex::Regex;
use rusqlite::{Connection, Transaction};
use std::collections::HashMap;
use std::fs;
use std::path::Path;

#[derive(Parser)]
#[command(name = "mysql-import")]
#[command(about = "Import MySQL SQL dump to SQLite")]
struct Args {
    /// MySQL SQL file path
    #[arg(short, long)]
    input: String,

    /// SQLite database path (default: ~/.sparrow/data/sparrow.db)
    #[arg(short, long)]
    output: Option<String>,

    /// Skip confirmation
    #[arg(short, long)]
    yes: bool,
}

fn main() -> Result<()> {
    let args = Args::parse();

    // Get default output path
    let output_path = args.output.unwrap_or_else(|| {
        let home = std::env::var("USERPROFILE")
            .or_else(|_| std::env::var("HOME"))
            .unwrap_or_else(|_| ".".to_string());
        format!("{}/.sparrow/data/sparrow.db", home)
    });

    // Check input file exists
    if !Path::new(&args.input).exists() {
        eprintln!("Error: Input file '{}' not found", args.input);
        std::process::exit(1);
    }

    // Read SQL file
    println!("Reading MySQL dump: {}", args.input);
    let sql_content = fs::read_to_string(&args.input)
        .with_context(|| format!("Failed to read {}", args.input))?;

    // Parse SQL statements
    let statements = parse_mysql_sql(&sql_content);
    println!("Found {} tables to import", statements.tables.len());

    if statements.tables.is_empty() && statements.inserts.is_empty() {
        println!("No data found to import.");
        return Ok(());
    }

    // Show summary
    for (table, rows) in &statements.inserts {
        println!("  - {}: {} rows", table, rows.len());
    }

    // Confirm
    if !args.yes {
        print!("\nImport to '{}' ? [Y/n]: ", output_path);
        use std::io::Write;
        std::io::stdout().flush()?;
        let mut input = String::new();
        std::io::stdin().read_line(&mut input)?;
        if !input.trim().is_empty() && !input.trim().eq_ignore_ascii_case("y") {
            println!("Cancelled.");
            return Ok(());
        }
    }

    // Ensure output directory exists
    if let Some(parent) = Path::new(&output_path).parent() {
        fs::create_dir_all(parent)?;
    }

    // Open SQLite database
    let mut conn = Connection::open(&output_path)
        .with_context(|| format!("Failed to open SQLite database: {}", output_path))?;

    // Import data
    import_to_sqlite(&mut conn, &statements)?;

    println!("\n✓ Import completed successfully!");
    println!("  Database: {}", output_path);

    Ok(())
}

struct ParsedSql {
    tables: Vec<String>,
    inserts: HashMap<String, Vec<Vec<String>>>,
}

fn parse_mysql_sql(sql: &str) -> ParsedSql {
    let mut tables = Vec::new();
    let mut inserts: HashMap<String, Vec<Vec<String>>> = HashMap::new();

    // Regex patterns
    let create_re = Regex::new(r"CREATE TABLE\s+`?(\w+)`?\s*\(").unwrap();
    let insert_re = Regex::new(r"INSERT INTO\s+`?(\w+)`?\s*VALUES\s*\((.+)\);").unwrap();

    // Find CREATE TABLE statements
    for cap in create_re.captures_iter(sql) {
        tables.push(cap[1].to_string());
    }

    // Find INSERT statements
    for cap in insert_re.captures_iter(sql) {
        let table = cap[1].to_string();
        let values_str = &cap[2];

        // Parse values (simple parsing for common cases)
        let rows = parse_insert_values(values_str);
        inserts.entry(table).or_default().extend(rows);
    }

    ParsedSql { tables, inserts }
}

fn parse_insert_values(values_str: &str) -> Vec<Vec<String>> {
    let mut rows = Vec::new();
    let mut current_row = Vec::new();
    let mut current_value = String::new();
    let mut in_string = false;
    let mut string_char = '\0';
    let mut escaped = false;

    for c in values_str.chars() {
        if escaped {
            current_value.push(c);
            escaped = false;
            continue;
        }

        if c == '\\' {
            escaped = true;
            current_value.push(c);
            continue;
        }

        if !in_string && (c == '\'' || c == '"') {
            in_string = true;
            string_char = c;
            current_value.push(c);
        } else if in_string && c == string_char {
            in_string = false;
            current_value.push(c);
        } else if !in_string && c == ',' {
            current_row.push(current_value.trim().to_string());
            current_value.clear();
        } else if !in_string && c == ')' {
            if !current_value.is_empty() {
                current_row.push(current_value.trim().to_string());
                current_value.clear();
            }
            if !current_row.is_empty() {
                rows.push(current_row.clone());
                current_row.clear();
            }
        } else {
            current_value.push(c);
        }
    }

    rows
}

fn import_to_sqlite(conn: &mut Connection, statements: &ParsedSql) -> Result<()> {
    let tx = conn.transaction()?;

    for (table, rows) in &statements.inserts {
        if rows.is_empty() {
            continue;
        }

        println!("Importing {}: {} rows...", table, rows.len());

        // Create table if not exists (simplified schema)
        let create_sql = format!(
            "CREATE TABLE IF NOT EXISTS {} (id INTEGER PRIMARY KEY AUTOINCREMENT, data TEXT)",
            table
        );
        tx.execute(&create_sql, [])?;

        // Clear existing data
        tx.execute(&format!("DELETE FROM {}", table), [])?;

        // Insert data
        let placeholders: String = (0..rows[0].len())
            .map(|i| if i == 0 { "?" } else { ",?" }.to_string())
            .collect();
        let insert_sql = format!("INSERT INTO {} VALUES (NULL, {})", table, placeholders);

        let mut stmt = tx.prepare(&insert_sql)?;

        for row in rows {
            let params: Vec<&dyn rusqlite::ToSql> = row
                .iter()
                .map(|v| v as &dyn rusqlite::ToSql)
                .collect();
            stmt.execute(&params[..])?;
        }
    }

    tx.commit()?;
    Ok(())
}
