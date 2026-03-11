import express, { Request, Response } from "express";
import path from "path";
import livereload from "livereload";
import connectLiveReload from "connect-livereload";
import axios from "axios";
import sql from 'mssql';	// need to run: npm install mssql
							// to get rid of "Cannot find...": npm install --save-dev @types/mssql
// PDF file
import { PDFDocument, PDFPage, rgb } from 'pdf-lib';
import * as fs from 'fs';
import multer from 'multer';

import cron from 'node-cron';

const app = express();
// Middleware: MUST be first
app.use(connectLiveReload());
const port = 3000;

// Since server.ts is in /src, "public" is in /src/public
const publicPath = path.join(__dirname, "public");

// ---- AUTO-REFRESH BROWSER SETUP ----
// Create a livereload server
const liveReloadServer = livereload.createServer();
//liveReloadServer.watch(publicPath); // Correct: Watches src/public
liveReloadServer.watch(path.join(__dirname));
// Refresh the browser when the server (Nodemon) finishes restarting
liveReloadServer.server.once("connection", () => {
    console.log("🟢 LiveReload connected to browser");
    setTimeout(() => {
        liveReloadServer.refresh("/");
    }, 100);
});

// SERVE STATIC FILES 
// Serves from src/public
app.use(express.static(publicPath));
// ---- END AUTO-REFRESH BROWSER SETUP ----

// 1. Add this middleware to parse incoming JSON bodies
app.use(express.json());

// wiout it, const id = req.body.id; will be undefined.
app.use(express.urlencoded({ extended: true }));

// 2. Database configuration (adjust with your actual DB credentials)
const dbConfig = {
    user: 'adminuser',
    password: 'VeryStrongPass3721!',
    server: '302-demo-sql-server.database.windows.net',
    database: '302demoDB',
    options: { encrypt: true } // Required for Azure
};

const upload = multer({ storage: multer.memoryStorage() });

// Routes:
app.get("/", (req: Request, res: Response) => {
	res.sendFile(path.join(publicPath, "index.html"));
});

app.get("/hello", (req: Request, res: Response) => {
    res.sendFile(path.join(publicPath, "hello.html"));
});

app.get("/hi", (req: Request, res: Response) => {
  res.send("Does it work for browser refresh ? res.send();");
});

app.get("/hi2", (req: Request, res: Response) => {
  res.end("yyyalso works for browser refresh with res.end();");
});

// Another route
app.get("/hi3", (req: Request, res: Response) => {
	res.send(`
	  <html>
	    <head>
	      <title>Browser Auto-Reload</title>
	    </head>
	    <body>
	      <h1>8768 Hello! Browser auto-reload NOT works!</h1>
	    </body>
	  </html>
	`);
});

// -----------------------------------------------------------------------
// java springbot access:       using: "/user/..."
// call java > database
app.get("/user/getUsersAboveAge/:age", async (req, res) => {
    try {
        const age = req.params.age;

        const response = await axios.get(`http://localhost:8080/api/users/above-age/${age}`);
        const user = response.data;

        res.send(`
            <html>
            <body>
                <h1>User age > ${age}</h1>
                <pre>${JSON.stringify(user, null, 2)}</pre>
            </body>
            </html>
        `);

    } catch (error) {
        res.send("Error fetching user");
    }
});

// Show form + optional result
app.get("/user/form", async (req, res) => {
    const id = req.query.id as string | undefined;
    const minAge = req.query.minAge as string | undefined;
    const page = req.query.page as string | undefined;
    const size = req.query.size as string | undefined;

    let resultSection = "";
    try {
        // 🔎 Single user
        if (id) {
            const response = await axios.get(`http://localhost:8080/api/users/${id}`);
            resultSection = `<pre>${JSON.stringify(response.data, null, 2)}</pre>`;
            console.log("aaa");
            console.log("bbb");
            console.log(response.data);
        }
        // 👥 Users above age
        else if (minAge) {
            const response = await axios.get(
                `http://localhost:8080/api/users/above-age/${minAge}`,
                {
                    params: {
                        page: page ?? 0,
                        size: size ?? 5
                    }
                }
            );

            const data = response.data;
            // Page<User> object has 'content' field
            resultSection = `<pre>${JSON.stringify(data.content, null, 2)}</pre>`;
        }
        // 📄 Pagination
        else if (page && size) {
            const response = await axios.get(`http://localhost:8080/api/users/above-age/${minAge}?page=${page}&size=${size}`);
            resultSection = `<pre>${JSON.stringify(response.data, null, 2)}</pre>`;
        }
    } catch (err) {
        resultSection = `<p style="color:red;">Error occurred</p>`;
    }

    res.send(`
        <html>
        <head>
            <style>
                body { font-family: Arial; padding: 40px; }
                input, button { padding: 8px; margin: 5px; }
                pre { background: #f4f4f4; padding: 15px; }
            </style>
        </head>    
        <body>
            <h1>User Management </h1>
            <center><h3>(Architecture: Browser → Node → Spring → DB)</h3></center>
            
            <h2>Find User By ID</h2>
            <form method="GET" action="/user/form">
                <input type="number" name="id" placeholder="User ID" required />
                <button type="submit">Search</button>
            </form>

            <h2>Users Above Age</h2>
            <form method="GET" action="/user/form">
                <input type="number" name="minAge" placeholder="Minimum Age" required />
                <button type="submit">Search</button>
            </form>

            <h2>Users Above Age, Pagination</h2>
            <form method="GET" action="/user/form">
                <input type="number" name="minAge" placeholder="Minimum Age" required />
                <input type="number" name="page" placeholder="Page Number" required />
                <input type="number" name="size" placeholder="Page Size" required />
                <button type="submit">Search</button>
            </form>

            <h2>Increase User Age</h2>
            <form method="POST" action="/user/increment">
                <input type="number" name="id" placeholder="User ID" required />
                <button type="submit">Increase Age</button>
            </form>

            <hr/>
            ${resultSection}

        </body>
        </html>
    `);
});

app.post("/user/increment", async (req, res) => {
    const id = req.body.id;

    try {
        await axios.patch(
            `http://localhost:8080/api/users/${id}/increment-age`
        );
        res.redirect("/user/form?id=" + id);
    } catch (err) {
        res.send("Error incrementing age");
    }
});

// -----------------------------------------------------------------------
// database access directly from Node (without Java in the middle)
//  using: "/api/data/..."
app.get("/api/data", (req:Request, res:Response) => {
	const items = [
		{id: 1, name: "adam"}, 
		{id: 2, name: "bill"},
		{id: 3, name: "crystal"}
	];
 	res.json(items);
});

app.get("/api/data/getFullUser/:id", async (req, res) => {
    try {
        let pool = await sql.connect(dbConfig);

        //const { name, age } = req.body;
        const id = req.params.id;
        const query = 'SELECT * FROM dbo.users where userid = @userid';
        
        // Execute an INSERT statement
        const result = await pool.request()
            .input('userid', sql.BigInt, id)
            .query(query);
        console.log('Query Result:', result.recordset);    
        res.status(201).send(`
            <html>
            <body>
                <h1>getFullUser</h1>
                <pre>${JSON.stringify(result.recordset, null, 2)}</pre>
            </body>
            </html>
        `);
    } catch (err) {
        res.status(500).send("Database error: " + err);
    }
});

app.get("/api/data/getUsersAboveAge/:age", async (req, res) => {
    try {
        let pool = await sql.connect(dbConfig);

        const age = req.params.age;
        const query = 'SELECT * FROM dbo.users where age > @param1';
        
        // Execute an INSERT statement
        const result = await pool.request()
            .input('param1', sql.BigInt, age)
            .query(query);
        console.log('Query Result:', result.recordset);    
        res.status(201).send(`
            <html>
            <body>
                <h1>getUsersAboveAge</h1>
                <pre>${JSON.stringify(result.recordset, null, 2)}</pre>
            </body>
            </html>
        `);
    } catch (err) {
        res.status(500).send("Database error: " + err);
    }
});

// using a REST Client (like Postman or the VS Code "REST Client" extension) to test this. 
// send a POST request with a JSON body
app.post("/api/data/addUser", async (req, res) => {
    const { userid, name, age, sex, address, email, department, title, superviser } = req.body;

    try {
        let pool = await sql.connect(dbConfig);
        
        // Start a transaction
        const transaction = new sql.Transaction(pool);
        await transaction.begin();

        try {
            // 1. Insert into users table
            await transaction.request()
                .input('userid', sql.BigInt, userid)
                .input('name', sql.NVarChar, name)
                .input('age', sql.Int, age)
                .input('sex', sql.NVarChar, sex)
                .input('address', sql.NVarChar, address)
                .input('email', sql.NVarChar, email)
                .query(`INSERT INTO dbo.users (userid, name, age, sex, address, email) 
                        VALUES (@userid, @name, @age, @sex, @address, @email)`);

            // 2. Insert into user_details table
            await transaction.request()
                .input('userid', sql.BigInt, userid)
                .input('department', sql.NVarChar, department)
                .input('title', sql.NVarChar, title)
                .input('superviser', sql.NVarChar, superviser)
                .query(`INSERT INTO dbo.user_details (userid, department, title, superviser) 
                        VALUES (@userid, @department, @title, @superviser)`);

            // Commit the transaction
            await transaction.commit();
            console.log('inserted:', 'userid:', userid);
            res.status(201).send("User and details added successfully!");
            
        } catch (err) {
            // Rollback if any part fails
            await transaction.rollback();
            throw err;
        }
    } catch (err) {
        res.status(500).send("Database error: " + err);
    }
});

// delete two tables with one request. Because of the foreign key, 
// you must delete from the child table first, then the parent table.
app.delete("/api/data/deleteUser/:userid", async (req, res) => {
    // Access the ID from req.params instead of req.body
    const { userid } = req.params;

    try {
        let pool = await sql.connect(dbConfig);
        const transaction = new sql.Transaction(pool);
        await transaction.begin();

        try {
            // Because you have foreign keys, you must still delete child records first
            // or use ON DELETE CASCADE as we discussed.
            await transaction.request()
                .input('userid', sql.BigInt, userid)
                .query(`DELETE FROM dbo.user_details WHERE userid = @userid`);

            const result = await transaction.request()
                .input('userid', sql.BigInt, userid)
                .query(`DELETE FROM dbo.users WHERE userid = @userid`);

            await transaction.commit();
            res.status(200).send("User deleted successfully!");
        } catch (err) {
            await transaction.rollback();
            throw err;
        }
    } catch (err) {
        res.status(500).send("Database error: " + err);
    }
});

// -----------------------------------------------------------------------
// simple transfer of digital documents via HTTP
// using Express and Multer
app.post('/modify-pdf', upload.single('pdf'), async (req, res) => {
  try {
    if (!req.file) {
      return res.status(400).send('No file uploaded.');
    }

    // 1. Load the uploaded PDF from memory
    const pdfDoc = await PDFDocument.load(req.file.buffer);
    const pages = pdfDoc.getPages();

    // 2. Perform modification
    if (pages.length > 0) {
        //const firstPage = pages[0];
        // Explicitly grab the first page by index using a safe getter
        const firstPage: PDFPage = pdfDoc.getPage(0);
        firstPage.drawText('Modified by API', { 
            x: 50, 
            y: 500, 
            size: 20, 
            color: rgb(0, 0, 0) 
        });
    } else {
        // Handle the case where the PDF is empty
        throw new Error('The uploaded PDF has no pages.');
    }
    // 3. Save as bytes
    const pdfBytes = await pdfDoc.save();

    // **** if want to save modified PDF on file system:
    // __dirname is .../frontend/src
    // path.join(__dirname, '..', 'temp') resolves to .../frontend/temp
    const outputDir = path.join(__dirname, '..', 'temp');
    // Ensure the directory exists before writing
    if (!fs.existsSync(outputDir)) {
        fs.mkdirSync(outputDir, { recursive: true });
    }

    const outputPath = path.join(outputDir, 'modified.pdf');
    fs.writeFileSync(outputPath, pdfBytes);

    // 4. Return the modified file
    res.setHeader('Content-Type', 'application/pdf');
    res.setHeader('Content-Disposition', 'attachment; filename=modified.pdf');
    res.send(Buffer.from(pdfBytes));
    
  } catch (error) {
    res.status(500).send('Error processing PDF: ' + error);
  }
});


// -----------------------------------------------------------------------

app.listen(port, () => {
    console.log(`🚀 Frontend running at http://localhost:${port}`);
    console.log(`📁 Serving files from: ${publicPath}`);
});

// Schedule a task to run at the start of every hour
cron.schedule('0 * * * *', () => {
    const tempDir = path.join(__dirname, '..', 'temp');
    const now = Date.now();
    const oneHour = 60 * 60 * 1000;

    fs.readdir(tempDir, (err, files) => {
        if (err) return console.error('Error reading temp dir:', err);

        files.forEach(file => {
            const filePath = path.join(tempDir, file);
            fs.stat(filePath, (err, stats) => {
                if (err) return;
                
                // If file is older than 1 hour, delete it
                if (now - stats.mtimeMs > oneHour) {
                    fs.unlink(filePath, (err) => {
                        if (err) console.error(`Failed to delete ${file}:`, err);
                        else console.log(`Deleted expired file: ${file}`);
                    });
                }
            });
        });
    });
});

// cd C:\dev\eclipseworkspace\demo\frontend
// code .
