import db from './src/config/db.js';

const checkSchema = async () => {
    try {
        const result = await db.query(`
      SELECT column_name, data_type 
      FROM information_schema.columns 
      WHERE table_name = 'responses';
    `);
        console.log('Responses columns:', result.rows);
        process.exit(0);
    } catch (error) {
        console.error('Error:', error);
        process.exit(1);
    }
};

checkSchema();
